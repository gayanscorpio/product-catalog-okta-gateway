package com.shop.order.exception;

import com.shop.order.exception.ServiceExceptions.ConflictException;
import com.shop.order.exception.ServiceExceptions.OrderNotFound;
import com.shop.order.port.ProductNotFound;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientException;

@RestControllerAdvice
class WebErrors {

	@ExceptionHandler({ OrderNotFound.class, ProductNotFound.class })
	ProblemDetail notFound(RuntimeException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(ConflictException.class)
	ProblemDetail conflict(ConflictException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler({ CallNotPermittedException.class, WebClientException.class })
	ProblemDetail catalogDown(Exception e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Catalog is temporarily unavailable");
	}
}
