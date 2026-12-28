package com.ecommerce.springecom.payload;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating an order")
public class OrderRequestDTO {

    @Schema(description = "Items to include in the order")
    @Valid
    @NotEmpty(message = "At least one order item is required")
    private List<OrderItemDTO> items;

    @Schema(description = "ID of the delivery address", example = "1")
    @NotNull(message = "Address ID is required")
    @Positive(message = "Address ID must be greater than zero")
    private Long address_id;

    @Schema(description = "Payment method used for the order", example = "Credit Card")
    @NotBlank(message = "Payment method is required")
    @Size(min = 3, message = "Payment method must contain at least 3 characters")
    private String paymentMethod;

    @Schema(description = "Payment gateway payment ID", example = "PAY-123456")
    private String pgPaymentId;

    @Schema(description = "Payment gateway status", example = "SUCCESS")
    private String pgStatus;

    @Schema(description = "Payment gateway response message", example = "Payment successful")
    private String pgResponseMessage;

    @Schema(description = "Payment gateway name", example = "Razorpay")
    private String pgName;
}
