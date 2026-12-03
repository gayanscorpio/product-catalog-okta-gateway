package com.shop.order.pricing;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PricingFactory {

  private final List<PricingStrategy> strategies;     // injected in @Order sequence

  public PricingFactory(List<PricingStrategy> strategies) {
    this.strategies = strategies;
  }

  public PricingStrategy forUser(Set<String> groups) {
    return strategies.stream().filter(s -> s.supports(groups)).findFirst().orElseThrow();
  }
}
