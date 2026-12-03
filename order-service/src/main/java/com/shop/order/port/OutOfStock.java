package com.shop.order.port;

public class OutOfStock extends RuntimeException {
  public OutOfStock(String message) { super(message); }
}
