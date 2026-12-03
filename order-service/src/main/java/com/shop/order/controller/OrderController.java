package com.shop.order.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shop.order.redis.OrderView;
import com.shop.order.service.CreateOrder;
import com.shop.order.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService service;

	public OrderController(OrderService service) {
		this.service = service;
	}

	@PostMapping
	@PreAuthorize("hasAuthority('SCOPE_order:write')")
	public ResponseEntity<OrderView> create(@RequestHeader("Idempotency-Key") String key,
			@RequestBody @Valid CreateOrder request, @AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.status(201).body(service.create(jwt.getSubject(), groups(jwt), key, request));
	}

	/** Always scoped to the caller: a user only ever lists their own orders. */
	@GetMapping
	@PreAuthorize("hasAuthority('SCOPE_order:read')")
	public List<OrderView> mine(@AuthenticationPrincipal Jwt jwt) {
		return service.listFor(jwt.getSubject());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAuthority('SCOPE_order:read')")
	public OrderView one(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		OrderView order = service.find(id);
		boolean owner = order.userId().equals(jwt.getSubject());
		if (!owner && !groups(jwt).contains("ADMIN")) {
			throw new AccessDeniedException("Not your order"); // fine-grained ownership check
		}
		return order;
	}

	private static Set<String> groups(Jwt jwt) {
		return Set.copyOf(Optional.ofNullable(jwt.getClaimAsStringList("groups")).orElse(List.of()));
	}
}
