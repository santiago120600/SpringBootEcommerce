package com.ecommerce.springecom.service;

import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartItemsCountDTO;
import com.ecommerce.springecom.payload.CartResponse;

public interface CartService {

    CartDTO addProductToCart(Long productId, Integer quantity);

    CartResponse getAllCarts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CartDTO getUserCart();

    CartDTO updateProductQuantity(Long productId, Long cartId, Integer quantity);

    void deleteProductFromCart(Long productId);

    void deleteProductFromCart(Long cartId, Long productId);

    CartItemsCountDTO getCartProductsCount(Long cartId);

}
