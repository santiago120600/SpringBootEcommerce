package com.ecommerce.springecom.payload;

import com.ecommerce.springecom.model.OrderStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for updating an order. Only provided fields are changed.")
public class OrderUpdateDTO {

    @NotNull
    @Schema(description = "New status of the order", example = "SHIPPED")
    private OrderStatus orderStatus;

    @NotNull
    @Schema(description = "ID of the delivery address", example = "1")
    @Positive(message = "Address ID must be greater than zero")
    private Long address_id;

    @NotBlank
    @Schema(description = "Payment method used", example = "Credit Card")
    @Size(min = 3, message = "Payment method must contain at least 3 characters")
    private String paymentMethod;

    @NotBlank
    @Schema(description = "Payment gateway payment ID", example = "PAY-123456")
    private String pgPaymentId;

    @NotBlank
    @Schema(description = "Payment gateway status", example = "SUCCESS")
    private String pgStatus;

    @NotBlank
    @Schema(description = "Payment gateway response message", example = "Payment successful")
    private String pgResponseMessage;

    @NotBlank
    @Schema(description = "Payment gateway name", example = "Razorpay")
    private String pgName;
}
