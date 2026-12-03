package com.shop.catalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public final class CatalogException {

	private CatalogException() {
	}

	public static class ProductNotFound extends RuntimeException {
		public ProductNotFound(Long id) {
			super("Product " + id + " not found");
		}
	}

	public static class OutOfStock extends RuntimeException {
		public OutOfStock(Long id) {
			super("Not enough stock for product " + id);
		}
	}

	@RestControllerAdvice
	static class Handler {

		@ExceptionHandler(ProductNotFound.class)
		ProblemDetail notFound(ProductNotFound e) {
			return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
		}

		@ExceptionHandler(OutOfStock.class)
		ProblemDetail outOfStock(OutOfStock e) {
			return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
		}
	}
}