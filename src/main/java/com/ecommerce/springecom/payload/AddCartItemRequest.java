package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddCartItemRequest {
    @Schema(description = "ID of the product to add to the cart", example = "1")
    @NotNull(message = "ProductId is required")
    @Positive(message = "ProductId must be greater than zero")
    private Long productId;

    @Schema(description = "Number of units of the product to add", example = "2")
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;
}
