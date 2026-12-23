package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemsCountDTO {
    @Schema(description = "Unique identifier of the cart", example = "1")
    private Long cartId;

    @Schema(description = "Total number of units across all products in the cart", example = "5")
    private Integer totalItems;

    @Schema(description = "Number of distinct products in the cart", example = "3")
    private Integer uniqueProducts;
}
