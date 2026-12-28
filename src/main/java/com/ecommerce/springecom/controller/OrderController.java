package com.ecommerce.springecom.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.springecom.config.AppConstants;
import com.ecommerce.springecom.payload.APIResponse;
import com.ecommerce.springecom.payload.OrderDTO;
import com.ecommerce.springecom.payload.OrderRequestDTO;
import com.ecommerce.springecom.payload.OrderUpdateDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@Tag(name = "Orders", description = "Endpoints for managing orders")
@AllArgsConstructor
public class OrderController {

    private OrderService orderService;

    @PostMapping("/orders")
    @Operation(summary = "Create order", description = "Creates an order for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order created successfully")
    })
    public ResponseEntity<OrderDTO> createOrder(
            @Valid @RequestBody OrderRequestDTO order) {
        OrderDTO orderDTO = orderService.createOrder(order);
        return new ResponseEntity<>(orderDTO, HttpStatus.OK);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get order by ID", description = "Returns a single order by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order retrieved successfully")
    })
    public ResponseEntity<OrderDTO> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long orderId) {
        return new ResponseEntity<>(orderService.getOrderById(orderId), HttpStatus.OK);
    }

    @GetMapping("/users/orders")
    @Operation(summary = "Get current user's orders", description = "Returns a paginated, sorted and filtered list of orders for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<OrderDTO>> getOrdersByUser(
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_ORDERS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Order status filter") @RequestParam(required = false) String orderStatus,
            @Parameter(description = "Partial, case-insensitive payment method filter") @RequestParam(required = false) String paymentMethod) {
        return new ResponseEntity<>(orderService.getOrdersByUser(pageNumber, pageSize, sortBy, sortOrder,
                orderStatus, paymentMethod), HttpStatus.OK);
    }

    @GetMapping("/admin/orders")
    @Operation(summary = "Get all orders", description = "Returns a paginated, sorted and filtered list of all orders (admin only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<OrderDTO>> getAllOrders(
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_ORDERS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Order status filter") @RequestParam(required = false) String orderStatus,
            @Parameter(description = "Partial, case-insensitive payment method filter") @RequestParam(required = false) String paymentMethod) {
        return new ResponseEntity<>(orderService.getAllOrders(pageNumber, pageSize, sortBy, sortOrder,
                orderStatus, paymentMethod), HttpStatus.OK);
    }

    @PutMapping("/orders/{orderId}")
    @Operation(summary = "Update order", description = "Updates an existing order by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order updated successfully")
    })
    public ResponseEntity<OrderDTO> updateOrder(
            @Parameter(description = "Order ID") @PathVariable Long orderId,
            @Valid @RequestBody OrderUpdateDTO order) {
        return new ResponseEntity<>(orderService.updateOrder(orderId, order), HttpStatus.OK);
    }

    @DeleteMapping("/orders/{orderId}")
    @Operation(summary = "Delete order", description = "Deletes an order by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order deleted successfully")
    })
    public ResponseEntity<APIResponse> deleteOrder(
            @Parameter(description = "Order ID") @PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return new ResponseEntity<>(new APIResponse("Order deleted successfully", true), HttpStatus.OK);
    }

}
