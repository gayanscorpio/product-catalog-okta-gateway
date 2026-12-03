package com.shop.order.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class VipPricing implements PricingStrategy {

  private static final BigDecimal FACTOR = new BigDecimal("0.90");   // 10% off

  @Override
  public boolean supports(Set<String> groups) {
    return groups.contains("VIP");
  }

  @Override
  public BigDecimal total(BigDecimal subtotal) {
    return subtotal.multiply(FACTOR).setScale(2, RoundingMode.HALF_UP);
  }
}
