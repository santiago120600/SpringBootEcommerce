package com.ecommerce.springecom.payload;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddProductsToCartRequest {
    @Schema(description = "List of products to add to the cart", example = "[{\"productId\": 1, \"quantity\": 2}]")
    @Valid
    @NotEmpty(message = "At least one cart item is required")
    private List<AddCartItemRequest> items;
}
