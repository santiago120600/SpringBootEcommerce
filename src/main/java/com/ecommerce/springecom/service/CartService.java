package com.ecommerce.springecom.service;

import java.util.List;

import com.ecommerce.springecom.payload.AddCartItemRequest;
import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartItemsCountDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;

public interface CartService {

    CartDTO addProductsToCart(List<AddCartItemRequest> items);

    ResponseWrapper<CartDTO> getAllCarts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String username, String email);

    CartDTO getUserCart();

    CartDTO getCartById(Long cartId);

    CartDTO updateProductQuantity(Long productId, Long cartId, Integer quantity);

    void deleteProductFromCart(Long productId);

    void deleteProductFromCart(Long cartId, Long productId);

    void deleteProductsFromCart(Long cartId, List<Long> productIds);

    void clearCart(Long cartId);

    CartItemsCountDTO getCartProductsCount(Long cartId);

}
