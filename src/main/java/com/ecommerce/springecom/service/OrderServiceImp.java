package com.ecommerce.springecom.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Address;
import com.ecommerce.springecom.model.AppRole;
import com.ecommerce.springecom.model.Cart;
import com.ecommerce.springecom.model.CartItem;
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
import com.ecommerce.springecom.payload.OrderUpdateDTO;
import com.ecommerce.springecom.payload.PaymentDTO;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.repository.AddressRepository;
import com.ecommerce.springecom.repository.CartItemRepository;
import com.ecommerce.springecom.repository.CartRepository;
import com.ecommerce.springecom.repository.OrderItemRepository;
import com.ecommerce.springecom.repository.OrderRepository;
import com.ecommerce.springecom.repository.PaymentRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;
import com.ecommerce.springecom.util.FilterUtils;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderServiceImp implements OrderService {

    private OrderRepository orderRepository;

    private OrderItemRepository orderItemRepository;

    private CartItemRepository cartItemRepository;

    private PaymentRepository paymentRepository;

    private ProductRepository productRepository;

    private AddressRepository addressRepository;

    private CartRepository cartRepository;

    private AuthUtil authUtil;

    private ModelMapper modelMapper;

    @Override
    @Transactional
    public OrderDTO createOrder(OrderRequestDTO orderRequest) {
        if (orderRequest == null || orderRequest.getCart_id() == null) {
            throw new APIException("Cart ID is required");
        }

        User user = authUtil.loggedInUser();
        Cart cart = cartRepository.findById(orderRequest.getCart_id())
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId",
                        orderRequest.getCart_id()));
        if (cart.getUser() == null || !cart.getUser().getUserId().equals(user.getUserId())) {
            throw new APIException("Cart does not belong to the logged in user");
        }

        Address address = addressRepository.findById(orderRequest.getAddress_id())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId",
                        orderRequest.getAddress_id()));
        if (user.getAddresses().stream()
                .noneMatch(a -> a.getAddressId().equals(address.getAddressId()))) {
            throw new APIException("Address does not belong to the logged in user");
        }

        List<CartItem> cartItems = new ArrayList<>(cart.getCartItems());
        if (cartItems.isEmpty()) {
            throw new APIException("Cart is empty");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        List<Product> productsToUpdate = new ArrayList<>();
        double totalAmount = 0.0;
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product == null) {
                throw new APIException("Product is required for every cart item");
            }
            Integer quantity = cartItem.getQuantity();
            if (quantity == null || quantity <= 0) {
                throw new APIException("Quantity must be greater than zero for every cart item");
            }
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
        savedOrder.setOrderItems(savedOrderItems);

        cart.getCartItems().clear();
        cartItemRepository.deleteAll(cartItems);
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);

        return mapOrderToDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long orderId) {
        return mapOrderToDTO(getAccessibleOrder(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseWrapper<OrderDTO> getOrdersByUser(Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder, String orderStatus, String paymentMethod) {
        Long userId = authUtil.loggedInUserId();
        return getPaginatedOrders(
                buildOrderSpecification(userId, orderStatus, paymentMethod),
                pageNumber, pageSize, sortBy, sortOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseWrapper<OrderDTO> getAllOrders(Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder, String orderStatus, String paymentMethod) {
        return getPaginatedOrders(
                buildOrderSpecification(null, orderStatus, paymentMethod),
                pageNumber, pageSize, sortBy, sortOrder);
    }

    @Override
    @Transactional
    public OrderDTO updateOrder(Long orderId, OrderUpdateDTO orderRequest) {
        if (orderRequest == null) {
            throw new APIException("Order update payload is required");
        }
        Order order = getAccessibleOrder(orderId);

        if (orderRequest.getOrderStatus() != null) {
            order.setOrderStatus(orderRequest.getOrderStatus());
        }

        if (orderRequest.getAddress_id() != null) {
            Address address = addressRepository.findById(orderRequest.getAddress_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId",
                            orderRequest.getAddress_id()));
            User owner = order.getUser();
            if (owner == null || owner.getAddresses().stream()
                    .noneMatch(a -> a.getAddressId().equals(address.getAddressId()))) {
                throw new APIException("Address does not belong to the order user");
            }
            order.setAddress(address);
        }

        if (hasPaymentUpdates(orderRequest)) {
            Payment payment = order.getPayment();
            if (payment == null) {
                throw new APIException("Order has no payment to update");
            }
            if (orderRequest.getPaymentMethod() != null) {
                if (orderRequest.getPaymentMethod().isBlank()) {
                    throw new APIException("Payment method must not be blank");
                }
                payment.setPaymentMethod(orderRequest.getPaymentMethod());
            }
            if (orderRequest.getPgPaymentId() != null) {
                payment.setPgPaymentId(orderRequest.getPgPaymentId());
            }
            if (orderRequest.getPgStatus() != null) {
                payment.setPgStatus(orderRequest.getPgStatus());
            }
            if (orderRequest.getPgResponseMessage() != null) {
                payment.setPgResponseMessage(orderRequest.getPgResponseMessage());
            }
            if (orderRequest.getPgName() != null) {
                payment.setPgName(orderRequest.getPgName());
            }
        }

        return mapOrderToDTO(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderDTO deleteOrder(Long orderId) {
        Order order = getAccessibleOrder(orderId);
        OrderDTO deletedOrder = mapOrderToDTO(order);

        List<OrderItem> orderItems = new ArrayList<>(order.getOrderItems());
        order.getOrderItems().clear();
        orderItemRepository.deleteAll(orderItems);
        orderItemRepository.flush();

        Payment payment = order.getPayment();
        order.setPayment(null);
        orderRepository.delete(order);
        orderRepository.flush();

        if (payment != null) {
            payment.setOrder(null);
            paymentRepository.delete(payment);
        }
        return deletedOrder;
    }

    private Order getAccessibleOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderId", orderId));
        User currentUser = authUtil.loggedInUser();
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getRoleName() == AppRole.ROLE_ADMIN);
        if (!isAdmin && (order.getUser() == null
                || !order.getUser().getUserId().equals(currentUser.getUserId()))) {
            throw new ResourceNotFoundException("Order", "orderId", orderId);
        }
        return order;
    }

    private boolean hasPaymentUpdates(OrderUpdateDTO request) {
        return request.getPaymentMethod() != null
                || request.getPgPaymentId() != null
                || request.getPgStatus() != null
                || request.getPgResponseMessage() != null
                || request.getPgName() != null;
    }

    private Specification<Order> buildOrderSpecification(Long userId, String orderStatus, String paymentMethod) {
        OrderStatus parsedStatus = parseOrderStatus(orderStatus);
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("userId"), userId));
            }
            if (parsedStatus != null) {
                predicates.add(cb.equal(root.get("orderStatus"), parsedStatus));
            }
            if (paymentMethod != null && !paymentMethod.isBlank()) {
                Join<Order, Payment> payment = root.join("payment", JoinType.LEFT);
                FilterUtils.addLikeFilter(predicates, cb, payment.get("paymentMethod"), paymentMethod);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private OrderStatus parseOrderStatus(String orderStatus) {
        if (orderStatus == null || orderStatus.isBlank()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(orderStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new APIException("Invalid orderStatus: " + orderStatus);
        }
    }

    private ResponseWrapper<OrderDTO> getPaginatedOrders(Specification<Order> spec, Integer pageNumber,
            Integer pageSize, String sortBy, String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);
        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Order.class, sortBy, sortOrder);
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Order> orderPage = orderRepository.findAll(spec, pageDetails);
        if (orderPage.getContent().isEmpty()) {
            throw new ResourceNotFoundException("Orders", "pageNumber", pageNumber.longValue());
        }

        ResponseWrapper<OrderDTO> response = new ResponseWrapper<>();
        response.setContent(orderPage.getContent().stream().map(this::mapOrderToDTO).toList());
        response.setLastPage(orderPage.isLast());
        response.setPageNumber(orderPage.getNumber());
        response.setPageSize(orderPage.getSize());
        response.setTotalElements(orderPage.getTotalElements());
        response.setTotalPages(orderPage.getTotalPages());
        return response;
    }

    private OrderDTO mapOrderToDTO(Order order) {
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setOrderId(order.getOrderId());
        List<OrderItem> items = order.getOrderItems() == null ? List.of() : order.getOrderItems();
        orderDTO.setItems(items.stream()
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
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setPayment(order.getPayment() == null ? null
                : modelMapper.map(order.getPayment(), PaymentDTO.class));
        orderDTO.setTotalAmount(order.getTotalAmount());
        orderDTO.setOrderStatus(order.getOrderStatus());
        orderDTO.setAddress(order.getAddress() == null ? null
                : modelMapper.map(order.getAddress(), AddressDTO.class));
        return orderDTO;
    }

}
