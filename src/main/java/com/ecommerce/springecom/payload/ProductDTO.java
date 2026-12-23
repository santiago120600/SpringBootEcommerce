package com.ecommerce.springecom.payload;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    @Schema(description = "Unique identifier of the product", example = "1")
    private Long productId;

    @Schema(description = "Name of the product", example = "Wireless Headphones")
    @NotBlank(message = "Product Name is required")
    @Size(min = 3, message = "Product Name must be at least 3 characters long")
    private String productName;

    @Schema(description = "Detailed description of the product", example = "Noise cancelling over-ear headphones")
    @Size(max = 500, message = "Product Description must be less than 500 characters")
    private String description;

    @Schema(description = "URL or file name of the product image", example = "headphones.jpg")
    private String image;

    @Schema(description = "Available stock quantity", example = "10")
    @NotNull(message = "Product Quantity is required")
    @Min(value = 0, message = "Product Quantity must be a non-negative number")
    private Integer quantity;

    @Schema(description = "Base price of the product", example = "199.99")
    @NotNull(message = "Product Price is required")
    @Positive(message = "Product Price must be a positive number")
    private double price;

    @Schema(description = "Discount percentage applied to the product", example = "10.0")
    @NotNull(message = "Product Discount is required")
    @PositiveOrZero(message = "Product Discount must be a positive number or zero")
    private double discount;

    @Schema(description = "Final price after applying the discount", example = "179.99")
    private double specialPrice;
}
