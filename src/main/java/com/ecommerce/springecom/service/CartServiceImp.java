package com.ecommerce.springecom.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Cart;
import com.ecommerce.springecom.model.CartItem;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.repository.CartItemRepository;
import com.ecommerce.springecom.repository.CartRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CartServiceImp implements CartService {

    private CartRepository cartRepository;

    private ProductRepository productRepository;

    private CartItemRepository cartItemRepository;

    private ModelMapper modelMapper;

    private AuthUtil authUtil;

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
        Cart cart = createCart();
        Optional<CartItem> existingItem = cartItemRepository.findByProductIdAndCartId(productId, cart.getCartId());
        if (existingItem.isPresent()) {
            throw new APIException(String.format("Product with productId: %s is already in the cart", productId));
        }
        if (product.getQuantity() == 0) {
            throw new APIException(String.format("Product with %s is not available", product.getProductName()));
        }
        if (product.getQuantity() < quantity) {
            throw new APIException(String.format("Not enought %s in stock. Make an order of less than or equal to %d",
                    product.getProductName(), product.getQuantity()));
        }

        CartItem cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setCart(cart);
        cartItem.setQuantity(quantity);
        cartItem.setDiscount(product.getDiscount());
        cartItem.setProductPrice(product.getPrice());
        cart.getCartItems().add(cartItem);
        cartItemRepository.save(cartItem);
        cart.setTotal_price(cart.getTotal_price() + (product.getSpecialPrice() * quantity));
        cartRepository.save(cart);
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<CartItem> cartItems = cart.getCartItems();
        Stream<ProductDTO> productDtoStream = cartItems.stream().map(item -> {
            ProductDTO map = modelMapper.map(item.getProduct(), ProductDTO.class);
            map.setQuantity(item.getQuantity());
            return map;
        });
        cartDTO.setProducts(productDtoStream.toList());
        return cartDTO;
    }

    private Cart createCart() {
        String email = authUtil.loggedInEmail();
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setTotal_price(0.00);
                    cart.setUser(authUtil.loggedInUser());
                    return cartRepository.save(cart);
                });
    }

}
