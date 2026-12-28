package com.ecommerce.springecom.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.model.User;


public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product>{
    public Page<Product> findByCategory(Category category, Pageable pageable);

    public Page<Product> findByUser(User user, Pageable pageable);

    public Page<Product> findByProductNameLikeIgnoreCase(String keyword, Pageable pageDetails);

    public Product findByProductName(String productName);
}
