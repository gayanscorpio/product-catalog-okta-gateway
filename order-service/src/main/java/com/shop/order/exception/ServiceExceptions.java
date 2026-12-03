package com.shop.order.exception;

public final class ServiceExceptions {
	private ServiceExceptions() {
	}

	public static class ConflictException extends RuntimeException {
		public ConflictException(String message) {
			super(message);
		}
	}

	public static class OrderNotFound extends RuntimeException {
		public OrderNotFound(Long id) {
			super("Order " + id + " not found");
		}
	}
}
