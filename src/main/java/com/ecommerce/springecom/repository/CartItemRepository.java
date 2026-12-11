package com.ecommerce.springecom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecommerce.springecom.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long>{
    @Query("SELECT ci FROM CartItem ci WHERE ci.product.id = ?1 AND ci.cart.id = ?2")
    Optional<CartItem> findByProductIdAndCartId(Long productId, Long cartId);

}
