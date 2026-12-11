package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.CartDTO;

public interface CartService {

    CartDTO addProductToCart(Long productId, Integer quantity);

}
