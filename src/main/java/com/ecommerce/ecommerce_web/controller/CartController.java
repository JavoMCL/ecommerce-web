package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.auth.user.User;
import com.ecommerce.ecommerce_web.auth.user.UserRepository;
import com.ecommerce.ecommerce_web.dto.CartItemDTO;
import com.ecommerce.ecommerce_web.dto.CartResponse;
import com.ecommerce.ecommerce_web.exception.InvalidInputException;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_web.exception.UnauthorizedException;
import com.ecommerce.ecommerce_web.model.CartItem;
import com.ecommerce.ecommerce_web.model.Product;
import com.ecommerce.ecommerce_web.repository.CartRepository;
import com.ecommerce.ecommerce_web.repository.ProductRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartController(CartRepository cartRepository,
                          ProductRepository productRepository,
                          UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/add/{id}")
    public CartResponse addToCart(@PathVariable("id") Long productId,
                                  @RequestParam(defaultValue = "1") int quantity,
                                  Authentication authentication) {
        validateQuantity(quantity);
        User user = getAuthenticatedUser(authentication);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        List<CartItem> items = cartRepository.findByUser(user);
        CartItem existingItem = items.stream()
                .filter(item -> item.getProduct() != null && item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
        if (existingItem != null) {
            long newQuantity = (long) existingItem.getAmount() + quantity;
            if (newQuantity > Integer.MAX_VALUE) {
                throw new InvalidInputException("Quantity is too large");
            }
            existingItem.setAmount((int) newQuantity);
            cartRepository.save(existingItem);
        } else {
            cartRepository.save(new CartItem(user, product, quantity));
        }
        return toResponse(cartRepository.findByUser(user));
    }

    @GetMapping("/view")
    public CartResponse viewCart(Authentication authentication) {
        return toResponse(cartRepository.findByUser(getAuthenticatedUser(authentication)));
    }

    @PostMapping("/remove")
    public CartResponse removeFromCart(@RequestParam Long itemId, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        CartItem item = findOwnedItem(itemId, user);
        cartRepository.delete(item);
        return toResponse(cartRepository.findByUser(user));
    }

    @PostMapping("/update")
    public CartResponse updateQuantity(@RequestParam Long itemId,
                                       @RequestParam int quantity,
                                       Authentication authentication) {
        validateQuantity(quantity);
        User user = getAuthenticatedUser(authentication);
        CartItem item = findOwnedItem(itemId, user);
        item.setAmount(quantity);
        cartRepository.save(item);
        return toResponse(cartRepository.findByUser(user));
    }

    @PostMapping("/checkout")
    public CartResponse checkout(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        cartRepository.deleteAll(cartRepository.findByUser(user));
        return new CartResponse(List.of(), 0.0);
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Authentication is required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user was not found"));
    }

    private CartItem findOwnedItem(Long itemId, User user) {
        CartItem item = cartRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        if (item.getUser() == null || !item.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Cart item not found");
        }
        return item;
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero");
        }
    }

    private CartResponse toResponse(List<CartItem> items) {
        List<CartItemDTO> itemDtos = items.stream()
                .map(item -> {
                    Product product = item.getProduct();
                    if (product == null) {
                        throw new IllegalStateException("Cart item has no product");
                    }
                    return new CartItemDTO(
                            item.getId(),
                            product.getId(),
                            product.getName(),
                            product.getDescription(),
                            product.getPrice(),
                            product.getImage(),
                            product.getImageType(),
                            item.getAmount(),
                            product.getPrice() * item.getAmount()
                    );
                })
                .toList();
        double total = itemDtos.stream().mapToDouble(CartItemDTO::lineTotal).sum();
        return new CartResponse(itemDtos, total);
    }
}
