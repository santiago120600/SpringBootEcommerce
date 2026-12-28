package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.OrderDTO;
import com.ecommerce.springecom.payload.OrderRequestDTO;
import com.ecommerce.springecom.payload.OrderUpdateDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;

public interface OrderService {

    OrderDTO createOrder(OrderRequestDTO order);

    OrderDTO getOrderById(Long orderId);

    ResponseWrapper<OrderDTO> getOrdersByUser(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String orderStatus, String paymentMethod);

    ResponseWrapper<OrderDTO> getAllOrders(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String orderStatus, String paymentMethod);

    OrderDTO updateOrder(Long orderId, OrderUpdateDTO order);

    OrderDTO deleteOrder(Long orderId);

}
