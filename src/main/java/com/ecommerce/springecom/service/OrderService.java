package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.OrderDTO;
import com.ecommerce.springecom.payload.OrderRequestDTO;

public interface OrderService {

    OrderDTO createOrder(OrderRequestDTO order);

}
