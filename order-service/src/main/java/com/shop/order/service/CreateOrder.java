package com.shop.order.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateOrder(@NotEmpty List<@Valid Item> items) {
  public record Item(@NotNull Long productId, @Min(1) @Max(100) int qty) {}
}
