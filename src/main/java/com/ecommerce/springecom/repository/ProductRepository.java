package com.ecommerce.springecom.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.model.Product;


public interface ProductRepository extends JpaRepository<Product, Long>{
    public Page<Product> findByCategory(Category category, Pageable pageable);

    public Page<Product> findByProductNameLikeIgnoreCase(String keyword, Pageable pageDetails);

    public Product findByProductName(String productName);
}
