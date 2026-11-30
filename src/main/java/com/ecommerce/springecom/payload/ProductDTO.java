package com.ecommerce.springecom.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;

    @NotBlank(message = "Product Name is required")
    private String productName;

    private String description;

    private String image;

    @NotBlank(message = "Product Quantity is required")
    private Integer quantity;

    @NotBlank(message = "Product Price is required")
    private double price;

    private double discount;
    
    private double specialPrice;
}
