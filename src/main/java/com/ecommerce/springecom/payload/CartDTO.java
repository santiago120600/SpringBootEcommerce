package com.ecommerce.springecom.payload;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long cartId;
    private double total_price = 0.0;
    private List<ProductDTO> products = new ArrayList<>();
}
