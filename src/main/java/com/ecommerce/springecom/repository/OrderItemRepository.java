package com.ecommerce.springecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}
