package com.shop.order.port;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/** Adapter: talks to the catalog team's HTTP API. Protected by a circuit breaker and timeouts. */
@Component
public class CatalogRestAdapter implements CatalogPort {

  private final WebClient catalog;

  public CatalogRestAdapter(WebClient catalogWebClient) {
    this.catalog = catalogWebClient;
  }

  @Override
  @CircuitBreaker(name = "catalog")
  public ProductInfo getProduct(long id) {
    try {
      return catalog.get().uri("/internal/products/{id}", id)
          .retrieve().bodyToMono(ProductInfo.class)
          .block(Duration.ofSeconds(2));
    } catch (WebClientResponseException.NotFound e) {
      throw new ProductNotFound(id);
    }
  }

  /** No automatic retry here: reserving stock is not idempotent. */
  @Override
  @CircuitBreaker(name = "catalog")
  public void reserve(List<ReserveLine> lines) {
    try {
      catalog.post().uri("/internal/reservations").bodyValue(lines)
          .retrieve().toBodilessEntity()
          .block(Duration.ofSeconds(3));
    } catch (WebClientResponseException.Conflict e) {
      throw new OutOfStock("Not enough stock");
    }
  }
}
