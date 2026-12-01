package com.ecommerce.springecom.payload;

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
    private Long productId;

    @NotBlank(message = "Product Name is required")
    @Size(min = 3, message = "Product Name must be at least 3 characters long")
    private String productName;

    @Size(max = 500, message = "Product Description must be less than 500 characters")
    private String description;

    private String image;

    @NotNull(message = "Product Quantity is required")
    @Min(value = 0, message = "Product Quantity must be a non-negative number")
    private Integer quantity;

    @NotNull(message = "Product Price is required")
    @Positive(message = "Product Price must be a positive number")
    private double price;

    @NotNull(message = "Product Discount is required")
    @PositiveOrZero(message = "Product Discount must be a positive number or zero")
    private double discount;
    
    private double specialPrice;
}
