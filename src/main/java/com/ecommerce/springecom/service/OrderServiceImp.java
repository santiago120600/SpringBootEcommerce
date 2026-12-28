package com.ecommerce.springecom.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Address;
import com.ecommerce.springecom.model.Order;
import com.ecommerce.springecom.model.OrderItem;
import com.ecommerce.springecom.model.OrderStatus;
import com.ecommerce.springecom.model.Payment;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.model.User;
import com.ecommerce.springecom.payload.AddressDTO;
import com.ecommerce.springecom.payload.OrderDTO;
import com.ecommerce.springecom.payload.OrderItemDTO;
import com.ecommerce.springecom.payload.OrderRequestDTO;
import com.ecommerce.springecom.payload.PaymentDTO;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.repository.AddressRepository;
import com.ecommerce.springecom.repository.OrderItemRepository;
import com.ecommerce.springecom.repository.OrderRepository;
import com.ecommerce.springecom.repository.PaymentRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderServiceImp implements OrderService {

    private OrderRepository orderRepository;

    private OrderItemRepository orderItemRepository;

    private PaymentRepository paymentRepository;

    private ProductRepository productRepository;

    private AddressRepository addressRepository;

    private AuthUtil authUtil;

    private ModelMapper modelMapper;

    @Override
    @Transactional
    public OrderDTO createOrder(OrderRequestDTO orderRequest) {
        if (orderRequest == null || orderRequest.getItems() == null || orderRequest.getItems().isEmpty()) {
            throw new APIException("At least one order item is required");
        }

        User user = authUtil.loggedInUser();
        Address address = addressRepository.findById(orderRequest.getAddress_id())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId",
                        orderRequest.getAddress_id()));
        if (user.getAddresses().stream()
                .noneMatch(a -> a.getAddressId().equals(address.getAddressId()))) {
            throw new APIException("Address does not belong to the logged in user");
        }

        Set<Long> seenProductIds = new HashSet<>();
        List<OrderItem> orderItems = new ArrayList<>();
        List<Product> productsToUpdate = new ArrayList<>();
        double totalAmount = 0.0;
        for (OrderItemDTO itemRequest : orderRequest.getItems()) {
            if (itemRequest == null || itemRequest.getProduct() == null
                    || itemRequest.getProduct().getProductId() == null) {
                throw new APIException("ProductId is required for every order item");
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new APIException("Quantity must be greater than zero for every order item");
            }
            Long productId = itemRequest.getProduct().getProductId();
            if (!seenProductIds.add(productId)) {
                throw new APIException("Duplicate productId values are not allowed");
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
            int quantity = itemRequest.getQuantity();
            if (product.getQuantity() < quantity) {
                throw new APIException(String.format(
                        "Not enough %s in stock. Available quantity: %d",
                        product.getProductName(), product.getQuantity()));
            }

            product.setQuantity(product.getQuantity() - quantity);
            productsToUpdate.add(product);

            double orderedProductPrice = product.getSpecialPrice();
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setDiscount(product.getDiscount());
            orderItem.setOrderedProductPrice(orderedProductPrice);
            orderItems.add(orderItem);
            totalAmount += orderedProductPrice * quantity;
        }

        Payment payment = new Payment();
        payment.setPaymentMethod(orderRequest.getPaymentMethod());
        payment.setPgPaymentId(orderRequest.getPgPaymentId());
        payment.setPgStatus(orderRequest.getPgStatus());
        payment.setPgResponseMessage(orderRequest.getPgResponseMessage());
        payment.setPgName(orderRequest.getPgName());
        Payment savedPayment = paymentRepository.save(payment);

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setPayment(savedPayment);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        orderItems.forEach(item -> item.setOrder(savedOrder));
        List<OrderItem> savedOrderItems = orderItemRepository.saveAll(orderItems);
        productRepository.saveAll(productsToUpdate);

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setOrderId(savedOrder.getOrderId());
        orderDTO.setItems(savedOrderItems.stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    itemDTO.setOrderItemId(item.getOrderItemId());
                    itemDTO.setProduct(modelMapper.map(item.getProduct(), ProductDTO.class));
                    itemDTO.setDiscount(item.getDiscount());
                    itemDTO.setOrderedProductPrice(item.getOrderedProductPrice());
                    itemDTO.setQuantity(item.getQuantity());
                    return itemDTO;
                })
                .toList());
        orderDTO.setOrderDate(savedOrder.getOrderDate());
        orderDTO.setPayment(modelMapper.map(savedPayment, PaymentDTO.class));
        orderDTO.setTotalAmount(savedOrder.getTotalAmount());
        orderDTO.setOrderStatus(savedOrder.getOrderStatus());
        orderDTO.setAddress(modelMapper.map(address, AddressDTO.class));
        return orderDTO;
    }

}
