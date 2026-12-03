package com.shop.order.domain;

import java.util.Map;
import java.util.Set;

/** State pattern (transition table): every legal lifecycle change is declared here, once. */
public enum OrderStatus {
  PENDING, CONFIRMED, REJECTED, SHIPPED, CANCELLED;

  private static final Map<OrderStatus, Set<OrderStatus>> NEXT = Map.of(
      PENDING, Set.of(CONFIRMED, REJECTED),
      CONFIRMED, Set.of(SHIPPED, CANCELLED));

  public OrderStatus to(OrderStatus target) {
    if (!NEXT.getOrDefault(this, Set.of()).contains(target)) {
      throw new IllegalStateException("Illegal order transition " + this + " -> " + target);
    }
    return target;
  }
}
