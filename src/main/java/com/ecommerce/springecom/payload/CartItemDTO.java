package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    @Schema(description = "Unique identifier of the cart item", example = "1")
    private Long cartItemId;

    @Schema(description = "Cart that owns this item")
    private CartDTO cart;

    @Schema(description = "Product details for this cart item")
    private ProductDTO product;

    @Schema(description = "Quantity of the product in the cart", example = "2")
    private Integer quantity;

    @Schema(description = "Discount percentage applied to the product", example = "10.0")
    private double discount;

    @Schema(description = "Price of the product after applying the discount", example = "179.99")
    private double productPrice;
}
