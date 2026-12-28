package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "An item within an order")
public class OrderItemDTO {
    @Schema(description = "Unique identifier of the order item", example = "1")
    private Long orderItemId;

    @Schema(description = "Product associated with the order item")
    @NotNull(message = "Product is required")
    private ProductDTO product;

    @Schema(description = "Discount percentage applied to the product", example = "10.0")
    @PositiveOrZero(message = "Discount must be positive or zero")
    private double discount;

    @Schema(description = "Price of the product at the time of ordering", example = "179.99")
    @PositiveOrZero(message = "Ordered product price must be positive or zero")
    private double orderedProductPrice;

    @Schema(description = "Quantity of the product ordered", example = "2")
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

}
