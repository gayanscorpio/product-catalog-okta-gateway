package com.shop.order.service;

import com.shop.order.domain.OrderLine;
import com.shop.order.domain.OrderStatus;
import com.shop.order.domain.ShopOrder;
import com.shop.order.exception.ServiceExceptions.ConflictException;
import com.shop.order.exception.ServiceExceptions.OrderNotFound;
import com.shop.order.port.CatalogPort;
import com.shop.order.port.OutOfStock;
import com.shop.order.port.ReserveLine;
import com.shop.order.pricing.PricingFactory;
import com.shop.order.redis.IdempotencyStore;
import com.shop.order.redis.OrderView;
import com.shop.order.repository.ShopOrderRepository;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

@Service
public class OrderService {

	private final ShopOrderRepository orders;
	private final CatalogPort catalog;
	private final PricingFactory pricing;
	private final IdempotencyStore idempotency;

	public OrderService(ShopOrderRepository orders, CatalogPort catalog, PricingFactory pricing,
			IdempotencyStore idempotency) {
		this.orders = orders;
		this.catalog = catalog;
		this.pricing = pricing;
		this.idempotency = idempotency;
	}

	/**
	 * Deliberately not @Transactional: a DB transaction must never stay open during
	 * a remote call. Each repository call below is its own short transaction.
	 */
	public OrderView create(String userId, Set<String> groups, String idempotencyKey, CreateOrder request) {
		var already = idempotency.find(userId, idempotencyKey);
		if (already.isPresent())
			return already.get(); // retry or double click
		if (!idempotency.tryLock(userId, idempotencyKey)) {
			throw new ConflictException("This order is already being processed");
		}

		try {
			// 1. prices come from catalog (a Redis cache hit on the catalog side)
			List<OrderLine> lines = request.items().stream().map(i -> {
				var p = catalog.getProduct(i.productId());
				return new OrderLine(p.id(), p.name(), p.price(), i.qty());
			}).toList();

			// 2. pricing rule chosen from the user's groups (Strategy)
			BigDecimal subtotal = lines.stream().map(OrderLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal total = pricing.forUser(groups).total(subtotal);

			// 3. save as PENDING, then try to reserve stock (all lines or nothing)
			ShopOrder order = orders.save(ShopOrder.pending(userId, lines, total));

			boolean reserved;
			try {
				catalog.reserve(lines.stream().map(l -> new ReserveLine(l.getProductId(), l.getQty())).toList());
				reserved = true;
			} catch (OutOfStock | CallNotPermittedException | WebClientException | IllegalStateException e) {
				reserved = false; // out of stock, or catalog unavailable
			}

			// 4. state machine decides if the transition is legal
			order.transitionTo(reserved ? OrderStatus.CONFIRMED : OrderStatus.REJECTED);
			OrderView view = OrderView.from(orders.save(order));

			idempotency.save(userId, idempotencyKey, view);
			return view;
		} catch (RuntimeException e) {
			idempotency.release(userId, idempotencyKey);
			throw e;
		}
	}

	public List<OrderView> listFor(String userId) {
		return orders.findByUserIdOrderByIdDesc(userId).stream().map(OrderView::from).toList();
	}

	public OrderView find(Long id) {
		return orders.findById(id).map(OrderView::from).orElseThrow(() -> new OrderNotFound(id));
	}
}
