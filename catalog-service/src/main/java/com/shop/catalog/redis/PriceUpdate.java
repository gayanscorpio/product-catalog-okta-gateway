package com.shop.catalog.redis;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PriceUpdate(@NotNull @DecimalMin("0.01") BigDecimal price) {
}
