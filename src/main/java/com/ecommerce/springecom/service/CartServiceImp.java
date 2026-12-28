package com.ecommerce.springecom.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Cart;
import com.ecommerce.springecom.model.CartItem;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.model.User;
import com.ecommerce.springecom.payload.AddCartItemRequest;
import com.ecommerce.springecom.payload.CartDTO;
import com.ecommerce.springecom.payload.CartItemsCountDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.repository.CartItemRepository;
import com.ecommerce.springecom.repository.CartRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;
import com.ecommerce.springecom.util.FilterUtils;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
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
    public CartDTO addProductsToCart(List<AddCartItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new APIException("At least one cart item is required");
        }

        List<Long> requestedProductIds = items.stream()
                .map(item -> {
                    if (item == null || item.getProductId() == null
                            || item.getQuantity() == null || item.getQuantity() <= 0) {
                        throw new APIException(
                                "ProductId and a positive quantity are required for every item");
                    }
                    return item.getProductId();
                })
                .toList();
        if (requestedProductIds.stream().distinct().count() != requestedProductIds.size()) {
            throw new APIException("Duplicate productId values are not allowed");
        }

        Cart cart = getCart();
        for (AddCartItemRequest item : items) {
            Long productId = item.getProductId();
            Integer quantity = item.getQuantity();

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
            Optional<CartItem> existingItem = cartItemRepository
                    .findByProductProductIdAndCartCartId(productId, cart.getCartId());
            if (existingItem.isPresent()) {
                throw new APIException(
                        String.format("Product with productId: %s is already in the cart", productId));
            }
            if (product.getQuantity() == 0) {
                throw new APIException(
                        String.format("Product with %s is not available", product.getProductName()));
            }
            if (product.getQuantity() < quantity) {
                throw new APIException(String.format(
                        "Not enought %s in stock. Make an order of less than or equal to %d",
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
        }
        cartRepository.save(cart);
        return mapCartToDTO(cart);
    }

    private Cart getCart() {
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
    public ResponseWrapper<CartDTO> getAllCarts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder,
            String username, String email) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);

        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Cart.class, sortBy, sortOrder);

        PageRequest pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Cart> cartPage = cartRepository.findAll(buildCartSpecification(username, email), pageDetails);
        List<Cart> carts = cartPage.getContent();
        if (carts.isEmpty()) {
            throw new ResourceNotFoundException("Carts", "pageNumber", pageNumber.longValue());
        }

        List<CartDTO> cartDTOs = carts.stream()
                .map(this::mapCartToDTO).toList();
        ResponseWrapper<CartDTO> cartResponse = new ResponseWrapper<>();
        cartResponse.setContent(cartDTOs);
        cartResponse.setLastPage(cartPage.isLast());
        cartResponse.setPageNumber(cartPage.getNumber());
        cartResponse.setPageSize(cartPage.getSize());
        cartResponse.setTotalElements(cartPage.getTotalElements());
        cartResponse.setTotalPages(cartPage.getTotalPages());
        return cartResponse;
    }

    private Specification<Cart> buildCartSpecification(String username, String email) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Cart, User> user = root.join("user", JoinType.LEFT);
            FilterUtils.addLikeFilter(predicates, cb, user.get("username"), username);
            FilterUtils.addLikeFilter(predicates, cb, user.get("email"), email);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public CartDTO getUserCart() {
        Cart cart = getCart();
        return mapCartToDTO(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartDTO getCartById(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        return mapCartToDTO(cart);
    }

    @Override
    @Transactional
    public CartDTO updateProductQuantity(Long productId, Long cartId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new APIException("Quantity must be a valid positive number");
        }

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        CartItem cartItem = cartItemRepository.findByProductProductIdAndCartCartId(productId,
                cart.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException("CartItem",
                        String.format("productId: %d and cartId: %d", productId, cart.getCartId())));

        Product product = cartItem.getProduct();
        if (quantity > product.getQuantity()) {
            throw new APIException(String.format(
                    "Not enough %s in stock. Make an order of less than or equal to %d",
                    product.getProductName(), product.getQuantity()));
        }

        int previousQuantity = cartItem.getQuantity();
        updateTotalPriceOnQuantityChange(cart, cartItem, previousQuantity, quantity);
        cartItem.setQuantity(quantity);

        cartItemRepository.save(cartItem);
        cartRepository.save(cart);

        return mapCartToDTO(cart);
    }

    private void updateTotalPriceOnQuantityChange(
            Cart cart,
            CartItem cartItem,
            int previousQuantity,
            int newQuantity) {
        int quantityDifference = newQuantity - previousQuantity;
        double itemTotal = quantityDifference * cartItem.getProduct().getSpecialPrice();
        cart.setTotalPrice(cart.getTotalPrice() + itemTotal);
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

    @Override
    @Transactional
    public void deleteProductsFromCart(Long cartId, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new APIException("At least one productId is required");
        }
        if (productIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new APIException("ProductId must be greater than zero");
        }
        if (productIds.stream().distinct().count() != productIds.size()) {
            throw new APIException("Duplicate productId values are not allowed");
        }

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        List<CartItem> itemsToRemove = new ArrayList<>();
        double removedTotal = 0.0;
        for (Long productId : productIds) {
            CartItem cartItem = cartItemRepository
                    .findByProductProductIdAndCartCartId(productId, cartId)
                    .orElseThrow(() -> new ResourceNotFoundException("CartItem",
                            String.format("productId: %d and cartId: %d", productId, cartId)));
            itemsToRemove.add(cartItem);
            removedTotal += cartItem.getProduct().getSpecialPrice() * cartItem.getQuantity();
        }

        Set<Long> cartItemIds = new HashSet<>();
        itemsToRemove.forEach(ci -> cartItemIds.add(ci.getCartItemId()));
        cart.setTotalPrice(Math.max(0.0, cart.getTotalPrice() - removedTotal));
        cart.getCartItems().removeIf(ci -> cartItemIds.contains(ci.getCartItemId()));
        cartItemRepository.deleteAll(itemsToRemove);
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        List<CartItem> cartItems = cartItemRepository.findByCartCartId(cartId);
        cart.getCartItems().clear();
        cartItemRepository.deleteAll(cartItems);
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartItemsCountDTO getCartProductsCount(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        int totalItems = cart.getCartItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
        int uniqueProducts = (int) cart.getCartItems().stream()
                .map(CartItem::getProduct)
                .map(Product::getProductId)
                .distinct()
                .count();

        return new CartItemsCountDTO(cartId, totalItems, uniqueProducts);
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
