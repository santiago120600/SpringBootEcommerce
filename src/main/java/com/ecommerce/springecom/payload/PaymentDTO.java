package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment details")
public class PaymentDTO {
    @Schema(description = "Unique identifier of the payment", example = "1")
    private Long paymentId;

    @Schema(description = "Payment method used", example = "Credit Card")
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
