package com.ecommerce.springecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long>{
    Optional<CartItem> findByProductProductIdAndCartCartId(Long productId, Long cartId);

    List<CartItem> findByCartCartId(Long cartId);

}
