package com.shop.order.pricing;

import java.math.BigDecimal;
import java.util.Set;

/** Strategy pattern: add a new pricing rule by adding a new class, no if/else chains. */
public interface PricingStrategy {
  boolean supports(Set<String> groups);
  BigDecimal total(BigDecimal subtotal);
}
