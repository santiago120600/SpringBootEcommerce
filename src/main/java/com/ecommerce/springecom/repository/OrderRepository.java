package com.ecommerce.springecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

}
