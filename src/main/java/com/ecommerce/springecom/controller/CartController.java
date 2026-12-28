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
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.payload.DeleteProductsFromCartRequest;
import com.ecommerce.springecom.payload.UpdateCartItemQuantityRequest;
import com.ecommerce.springecom.service.CartService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Cart", description = "Endpoints for managing shopping carts")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/carts/products/")
    @Operation(summary = "Add products to cart", description = "Adds one or more products to the authenticated user's cart")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Products added to cart successfully")
    })
    public ResponseEntity<CartDTO> addProductsToCart(
            @Valid @RequestBody AddProductsToCartRequest request) {
        CartDTO cartDTO = cartService.addProductsToCart(request.getItems());
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    @Operation(summary = "Get all carts", description = "Returns a paginated, sorted and filtered list of all carts")
    @ApiResponses({
            @ApiResponse(responseCode = "302", description = "Carts retrieved successfully")
    })
    public ResponseEntity<ResponseWrapper<CartDTO>> getCarts(
            @Parameter(description = "Page number") @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @Parameter(description = "Page size") @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @Parameter(description = "Field to sort by") @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CARTS_BY, required = false) String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @Parameter(description = "Partial, case-insensitive username filter") @RequestParam(required = false) String username,
            @Parameter(description = "Partial, case-insensitive email filter") @RequestParam(required = false) String email
    ) {
        ResponseWrapper<CartDTO> cartDTOs = cartService.getAllCarts(pageNumber, pageSize, sortBy, sortOrder, username, email);
        return new ResponseEntity<ResponseWrapper<CartDTO>>(cartDTOs, HttpStatus.FOUND);
    }

    @GetMapping("/carts/users/cart")
    @Operation(summary = "Get user cart", description = "Returns the authenticated user's cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User cart retrieved successfully")
    })
    public ResponseEntity<CartDTO> getUserCart() {
        CartDTO cartDTO = cartService.getUserCart();
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }

    @GetMapping("/carts/{cartId}")
    @Operation(summary = "Get cart by ID", description = "Returns a single cart by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully")
    })
    public ResponseEntity<CartDTO> getCartById(
            @Parameter(description = "Cart ID") @PathVariable Long cartId) {
        CartDTO cartDTO = cartService.getCartById(cartId);
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }

    @PatchMapping("/carts/{cartId}/products/{productId}")
    @Operation(summary = "Update product quantity", description = "Updates the quantity of a product in a cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product quantity updated successfully")
    })
    public ResponseEntity<CartDTO> updateProductQuantity(

            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Cart ID") @PathVariable Long cartId,
            @RequestBody UpdateCartItemQuantityRequest request) {
        CartDTO cartDTO = cartService.updateProductQuantity(productId, cartId, request.getQuantity());
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }

    @GetMapping("/carts/{cartId}/products/count")
    @Operation(summary = "Get cart products count", description = "Returns the number of products in a cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product count retrieved successfully")
    })
    public ResponseEntity<CartItemsCountDTO> getCartProductsCount(
            @Parameter(description = "Cart ID") @PathVariable Long cartId) {
        CartItemsCountDTO result = cartService.getCartProductsCount(cartId);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/carts/{cartId}/product/{productId}")
    @Operation(summary = "Delete product from cart", description = "Removes a single product from a cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product removed from cart successfully")
    })
    public ResponseEntity<APIResponse> deleteProductFromCart(
        @Parameter(description = "Cart ID") @PathVariable Long cartId,
        @Parameter(description = "Product ID") @PathVariable Long productId
    ) {
        cartService.deleteProductFromCart(cartId, productId);
        return new ResponseEntity<APIResponse>(new APIResponse("Product deleted from cart", true), HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/products")
    @Operation(summary = "Delete products from cart", description = "Removes multiple products from a cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products removed from cart successfully")
    })
    public ResponseEntity<APIResponse> deleteProductsFromCart(
            @Parameter(description = "Cart ID") @PathVariable Long cartId,
            @Valid @RequestBody DeleteProductsFromCartRequest request) {
        cartService.deleteProductsFromCart(cartId, request.getProductIds());
        return new ResponseEntity<APIResponse>(
                new APIResponse("Products deleted from cart", true), HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/clear")
    @Operation(summary = "Clear cart", description = "Removes all products from a cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart cleared successfully")
    })
    public ResponseEntity<APIResponse> clearCart(@Parameter(description = "Cart ID") @PathVariable Long cartId) {
        cartService.clearCart(cartId);
        return new ResponseEntity<APIResponse>(
                new APIResponse("Cart cleared successfully", true), HttpStatus.OK);
    }
}
