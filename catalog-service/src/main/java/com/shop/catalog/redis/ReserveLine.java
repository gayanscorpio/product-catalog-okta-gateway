package com.shop.catalog.redis;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReserveLine(@NotNull Long productId, @Min(1) int qty) {
}
