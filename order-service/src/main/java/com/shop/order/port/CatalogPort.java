package com.shop.order.port;

import java.util.List;

/** Port: the order domain only knows this interface, never HTTP, tokens or the catalog's URLs. */
public interface CatalogPort {
  ProductInfo getProduct(long id);
  void reserve(List<ReserveLine> lines);
}
