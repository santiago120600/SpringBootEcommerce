package com.ecommerce.springecom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.Cart;

public interface CartRepository extends JpaRepository<Cart, Long>{

    Optional<Cart> findByUserEmail(String email);

}
