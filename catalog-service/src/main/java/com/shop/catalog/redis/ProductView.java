package com.shop.catalog.redis;

import java.io.Serializable;
import java.math.BigDecimal;

import com.shop.catalog.domain.Product;

/**
 * What gets cached in Redis: details that change rarely. Stock is deliberately
 * NOT here.
 */
public record ProductView(Long id, String sku, String name, String description, BigDecimal price)
		implements Serializable {

	public static ProductView from(Product p) {
		return new ProductView(p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getPrice());
	}
}
