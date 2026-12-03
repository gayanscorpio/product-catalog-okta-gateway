package com.shop.catalog.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.shop.catalog.dto.PageDto;
import com.shop.catalog.redis.PriceUpdate;
import com.shop.catalog.redis.ProductView;
import com.shop.catalog.redis.ReserveLine;
import com.shop.catalog.service.ProductService;

@RestController
public class ProductController {

	private final ProductService service;

	public ProductController(ProductService service) {
		this.service = service;
	}

	// ---- public API: routed by the gateway (/api/products/**) ----

	@GetMapping("/api/products")
	@PreAuthorize("hasAuthority('SCOPE_catalog:read')")
	public PageDto<ProductView> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.list(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
	}

	@GetMapping("/api/products/{id}")
	@PreAuthorize("hasAuthority('SCOPE_catalog:read')")
	public ProductView get(@PathVariable Long id) {
		return service.get(id);
	}

	@PutMapping("/api/products/{id}/price")
	@PreAuthorize("hasRole('ADMIN')")
	public ProductView updatePrice(@PathVariable Long id, @RequestBody @Valid PriceUpdate update) {
		return service.updatePrice(id, update.price());
	}

	// ---- internal API: NOT routed by the gateway, called service-to-service ----

	@GetMapping("/internal/products/{id}")
	@PreAuthorize("hasAuthority('SCOPE_catalog:read')")
	public ProductView internalGet(@PathVariable Long id) {
		return service.get(id);
	}

	@PostMapping("/internal/reservations")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasAuthority('SCOPE_catalog:reserve')")
	public void reserve(@RequestBody List<@Valid ReserveLine> lines) {
		service.reserve(lines);
	}

}
