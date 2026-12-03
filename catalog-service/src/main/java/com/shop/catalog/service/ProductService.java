package com.shop.catalog.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.catalog.dto.PageDto;
import com.shop.catalog.exception.CatalogException.OutOfStock;
import com.shop.catalog.exception.CatalogException.ProductNotFound;
import com.shop.catalog.redis.ProductView;
import com.shop.catalog.redis.ReserveLine;
import com.shop.catalog.repository.ProductRepository;

@Service
public class ProductService {

	private final ProductRepository repo;

	public ProductService(ProductRepository repo) {
		this.repo = repo;
	}

	/**
	 * sync = true: on a miss only one thread hits MySQL, the others wait (no
	 * stampede).
	 */
	@Cacheable(cacheNames = "product", key = "#id", sync = true)
	public ProductView get(Long id) {
		return repo.findById(id).map(ProductView::from).orElseThrow(() -> new ProductNotFound(id));
	}

	@Cacheable(cacheNames = "productList", key = "#page + ':' + #size")
	public PageDto<ProductView> list(int page, int size) {
		var result = repo.findAll(PageRequest.of(page, size, Sort.by("id")));
		return new PageDto<>(result.getContent().stream().map(ProductView::from).toList(), page, size,
				result.getTotalElements());
	}

	@Caching(evict = { @CacheEvict(cacheNames = "product", key = "#id"),
			@CacheEvict(cacheNames = "productList", allEntries = true) })
	@Transactional
	public ProductView updatePrice(Long id, BigDecimal price) {
		var p = repo.findById(id).orElseThrow(() -> new ProductNotFound(id));
		p.setPrice(price);
		return ProductView.from(p);
	}

	/**
	 * All-or-nothing: if any line is short, the exception rolls the whole
	 * transaction back.
	 */
	@Transactional
	public void reserve(List<ReserveLine> lines) {
		for (var line : lines) {
			if (repo.decrementStock(line.productId(), line.qty()) == 0) {
				throw new OutOfStock(line.productId());
			}
		}
	}

}
