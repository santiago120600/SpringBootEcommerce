package com.ecommerce.springecom.payload;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddProductsToCartRequest {
    @Valid
    @NotEmpty(message = "At least one cart item is required")
    private List<AddCartItemRequest> items;
}
