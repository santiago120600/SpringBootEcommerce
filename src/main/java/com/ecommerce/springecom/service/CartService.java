package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartResponse;

public interface CartService {

    CartDTO addProductToCart(Long productId, Integer quantity);

    CartResponse getAllCarts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CartDTO getUserCart();

    CartDTO updateProductQuantity(Long productId, String operation);

    void deleteProductFromCart(Long productId);

    void deleteProductFromCart(Long cartId, Long productId);

}
