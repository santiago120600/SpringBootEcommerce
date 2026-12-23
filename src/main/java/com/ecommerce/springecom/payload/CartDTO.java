package com.ecommerce.springecom.payload;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    @Schema(description = "Unique identifier of the cart", example = "1")
    private Long cartId;

    @Schema(description = "Total price of all items in the cart", example = "1799.99")
    private double totalPrice = 0.0;

    @Schema(description = "Products currently in the cart", example = "[]")
    private List<ProductDTO> products = new ArrayList<>();
}
