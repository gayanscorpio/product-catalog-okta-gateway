package com.shop.order.redis;

import com.shop.order.domain.OrderStatus;
import com.shop.order.domain.ShopOrder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderView(Long id, String userId, OrderStatus status, BigDecimal total, Instant createdAt,
		List<LineView> lines) {

	public record LineView(Long productId, String name, BigDecimal unitPrice, int qty) {
	}

	public static OrderView from(ShopOrder o) {
		return new OrderView(o.getId(), o.getUserId(), o.getStatus(), o.getTotal(), o.getCreatedAt(), o.getLines()
				.stream().map(l -> new LineView(l.getProductId(), l.getName(), l.getUnitPrice(), l.getQty())).toList());
	}
}
