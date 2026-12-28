package com.ecommerce.springecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.springecom.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

}
