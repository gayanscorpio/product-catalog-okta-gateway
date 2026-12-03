package com.shop.order.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class StandardPricing implements PricingStrategy {

  @Override
  public boolean supports(Set<String> groups) {
    return true;                                  // fallback: everybody else
  }

  @Override
  public BigDecimal total(BigDecimal subtotal) {
    return subtotal.setScale(2, RoundingMode.HALF_UP);
  }
}
