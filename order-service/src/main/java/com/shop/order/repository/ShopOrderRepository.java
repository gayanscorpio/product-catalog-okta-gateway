package com.shop.order.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shop.order.domain.ShopOrder;

public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {
	List<ShopOrder> findByUserIdOrderByIdDesc(String userId);
}
