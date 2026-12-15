package com.ecommerce.springecom.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemsCountDTO {
    private Long cartId;
    private Integer totalItems;
    private Integer uniqueProducts;
}
