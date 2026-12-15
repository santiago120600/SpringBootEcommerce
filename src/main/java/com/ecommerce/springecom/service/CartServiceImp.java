package com.ecommerce.springecom.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Cart;
import com.ecommerce.springecom.model.CartItem;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartResponse;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.repository.CartItemRepository;
import com.ecommerce.springecom.repository.CartRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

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
    @Transactional
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
        Cart cart = createCart();
        Optional<CartItem> existingItem = cartItemRepository.findByProductProductIdAndCartCartId(productId,
                cart.getCartId());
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
        updateTotalPriceOnAdd(cart, cartItem);
        cartRepository.save(cart);
        return mapCartToDTO(cart);
    }

    private Cart createCart() {
        String email = authUtil.loggedInEmail();
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setTotalPrice(0.00);
                    cart.setUser(authUtil.loggedInUser());
                    return cartRepository.save(cart);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getAllCarts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);

        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Cart.class, sortBy, sortOrder);

        PageRequest pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Cart> cartPage = cartRepository.findAll(pageDetails);
        List<Cart> carts = cartPage.getContent();
        if (carts.isEmpty()) {
            throw new ResourceNotFoundException("Carts", "pageNumber", pageNumber.longValue());
        }

        List<CartDTO> cartDTOs = carts.stream()
                .map(this::mapCartToDTO).toList();
        CartResponse CartResponse = new CartResponse();
        CartResponse.setContent(cartDTOs);
        CartResponse.setLastPage(cartPage.isLast());
        CartResponse.setPageNumber(cartPage.getNumber());
        CartResponse.setPageSize(cartPage.getSize());
        CartResponse.setTotalElements(cartPage.getTotalElements());
        CartResponse.setTotalPages(cartPage.getTotalPages());
        return CartResponse;
    }

    @Override
    public CartDTO getUserCart() {
        Cart cart = createCart();
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO updateProductQuantity(Long productId, String operation) {
        return new CartDTO();
    }

    @Override
    @Transactional
    public void deleteProductFromCart(Long productId) {
        String email = authUtil.loggedInEmail();
        Cart cart = cartRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "User Email",
                        email));
        CartItem cartItem = cartItemRepository.findByProductProductIdAndCartCartId(productId,
                cart.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException("CartItem",
                        String.format("productId: %d and cartId: %d", productId, cart.getCartId())));
        // recalculate total price
        updateTotalPriceOnRemove(cart, cartItem);

        cart.getCartItems().removeIf(ci -> ci.getCartItemId().equals(cartItem.getCartItemId()));

        cartItemRepository.deleteById(cartItem.getCartItemId());
    }

    @Override
    @Transactional
    public void deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        CartItem cartItem = cartItemRepository.findByProductProductIdAndCartCartId(productId, cartId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem",
                        String.format("productId: %d and cartId: %d", productId, cartId)));

        // recalculate total price
        updateTotalPriceOnRemove(cart, cartItem);

        // Remove by ID because the collection may contain a different entity instance
        // than the one returned by the cart-item query.
        cart.getCartItems().removeIf(ci -> ci.getCartItemId().equals(cartItem.getCartItemId()));

        cartItemRepository.delete(cartItem);
    }

    private void updateTotalPriceOnAdd(Cart cart, CartItem cartItem) {
        double itemTotal = cartItem.getProduct().getSpecialPrice() * cartItem.getQuantity();
        cart.setTotalPrice(cart.getTotalPrice() + itemTotal);
    }

    private void updateTotalPriceOnRemove(Cart cart, CartItem cartItem) {
        double itemTotal = cartItem.getProduct().getSpecialPrice() * cartItem.getQuantity();
        cart.setTotalPrice(cart.getTotalPrice() - itemTotal);
    }

    private CartDTO mapCartToDTO(Cart cart) {
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        Stream<ProductDTO> productDtoStream = cart.getCartItems().stream().map(item -> {
            ProductDTO productDTO = modelMapper.map(item.getProduct(), ProductDTO.class);
            productDTO.setQuantity(item.getQuantity());
            return productDTO;
        });
        cartDTO.setProducts(productDtoStream.toList());
        return cartDTO;
    }

}
