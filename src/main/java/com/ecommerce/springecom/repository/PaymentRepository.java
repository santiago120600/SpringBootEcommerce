package com.ecommerce.springecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
