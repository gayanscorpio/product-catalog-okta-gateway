package com.shop.order.port;

import java.math.BigDecimal;

public record ProductInfo(Long id, String sku, String name, BigDecimal price) {}
