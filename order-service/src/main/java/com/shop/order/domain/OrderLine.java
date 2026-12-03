package com.shop.order.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class OrderLine {

	@Column(name = "product_id", nullable = false)
	private Long productId;
	@Column(nullable = false)
	private String name;
	@Column(name = "unit_price", nullable = false)
	private BigDecimal unitPrice;
	@Column(nullable = false)
	private int qty;

	protected OrderLine() {
	}

	public OrderLine(Long productId, String name, BigDecimal unitPrice, int qty) {
		this.productId = productId;
		this.name = name;
		this.unitPrice = unitPrice;
		this.qty = qty;
	}

	public Long getProductId() {
		return productId;
	}

	public String getName() {
		return name;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public int getQty() {
		return qty;
	}

	public BigDecimal lineTotal() {
		return unitPrice.multiply(BigDecimal.valueOf(qty));
	}
}
