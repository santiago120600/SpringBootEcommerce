package com.ecommerce.springecom.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.springecom.payload.OrderDTO;
import com.ecommerce.springecom.payload.OrderRequestDTO;
import com.ecommerce.springecom.service.OrderService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class OrderController {

    private OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderDTO> createOrder(
            @Valid @RequestBody OrderRequestDTO order
        ) {
        OrderDTO orderDTO = orderService.createOrder(order);
        return new ResponseEntity<>(orderDTO, HttpStatus.OK);
    }

}
