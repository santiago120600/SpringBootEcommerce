package com.ecommerce.springecom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.springecom.config.AppConstants;
import com.ecommerce.springecom.payload.APIResponse;
import com.ecommerce.springecom.payload.AddProductsToCartRequest;
import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartItemsCountDTO;
import com.ecommerce.springecom.payload.CartResponse;
import com.ecommerce.springecom.payload.DeleteProductsFromCartRequest;
import com.ecommerce.springecom.payload.UpdateCartItemQuantityRequest;
import com.ecommerce.springecom.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/carts/products/")
    public ResponseEntity<CartDTO> addProductsToCart(
            @Valid @RequestBody AddProductsToCartRequest request) {
        CartDTO cartDTO = cartService.addProductsToCart(request.getItems());
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    public ResponseEntity<CartResponse> getCarts(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CARTS_BY, required = false) String sortBy,
        @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ) {
        CartResponse cartDTOs = cartService.getAllCarts(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<CartResponse>(cartDTOs, HttpStatus.FOUND);
    }

    @GetMapping("/carts/users/cart")
    public ResponseEntity<CartDTO> getUserCart() {
        CartDTO cartDTO = cartService.getUserCart();
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }

    @PatchMapping("/carts/{cartId}/products/{productId}")
    public ResponseEntity<CartDTO> updateProductQuantity(
            @PathVariable Long productId,
            @PathVariable Long cartId,
            @RequestBody UpdateCartItemQuantityRequest request) {
        CartDTO cartDTO = cartService.updateProductQuantity(productId, cartId, request.getQuantity());
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }

    @GetMapping("/carts/{cartId}/products/count")
    public ResponseEntity<CartItemsCountDTO> getCartProductsCount(
            @PathVariable Long cartId) {
        CartItemsCountDTO result = cartService.getCartProductsCount(cartId);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/carts/{cartId}/product/{productId}")
    public ResponseEntity<APIResponse> deleteProductFromCart(
        @PathVariable Long cartId,
        @PathVariable Long productId
    ) {
        cartService.deleteProductFromCart(cartId, productId);
        return new ResponseEntity<APIResponse>(new APIResponse("Product deleted from cart", true), HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/products")
    public ResponseEntity<APIResponse> deleteProductsFromCart(
            @PathVariable Long cartId,
            @Valid @RequestBody DeleteProductsFromCartRequest request) {
        cartService.deleteProductsFromCart(cartId, request.getProductIds());
        return new ResponseEntity<APIResponse>(
                new APIResponse("Products deleted from cart", true), HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/clear")
    public ResponseEntity<APIResponse> clearCart(@PathVariable Long cartId) {
        cartService.clearCart(cartId);
        return new ResponseEntity<APIResponse>(
                new APIResponse("Cart cleared successfully", true), HttpStatus.OK);
    }
}
