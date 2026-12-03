package com.shop.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shop.catalog.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	/**
	 * Atomic decrement: the WHERE clause prevents overselling even with concurrent
	 * orders.
	 */
	@Modifying(clearAutomatically = true)
	@Query("update Product p set p.stock = p.stock - :qty where p.id = :id and p.stock >= :qty")
	int decrementStock(@Param("id") Long id, @Param("qty") int qty);

}
