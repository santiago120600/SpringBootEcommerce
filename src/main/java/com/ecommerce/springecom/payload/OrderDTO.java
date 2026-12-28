package com.ecommerce.springecom.payload;

import java.time.LocalDate;
import java.util.List;

import com.ecommerce.springecom.model.OrderStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order details")
public class OrderDTO {
    @Schema(description = "Unique identifier of the order", example = "1")
    private Long orderId;

    @Schema(description = "Items included in the order")
    @NotEmpty(message = "Order must contain at least one item")
    private List<OrderItemDTO> items;

    @Schema(description = "Date the order was placed", example = "2026-12-28")
    @NotNull(message = "Order date is required")
    private LocalDate orderDate;

    @Schema(description = "Payment details for the order")
    @NotNull(message = "Payment is required")
    private PaymentDTO payment;

    @Schema(description = "Total amount of the order", example = "1799.99")
    @PositiveOrZero(message = "Total amount must be positive or zero")
    private double totalAmount;

    @Schema(description = "Current status of the order", example = "PENDING")
    @NotNull(message = "Order status is required")
    private OrderStatus orderStatus;

    @Schema(description = "Delivery address for the order")
    @NotNull(message = "Address is required")
    private AddressDTO address;
}
