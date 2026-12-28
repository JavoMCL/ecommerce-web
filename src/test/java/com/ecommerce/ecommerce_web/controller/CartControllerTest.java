package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.auth.user.User;
import com.ecommerce.ecommerce_web.auth.user.UserRepository;
import com.ecommerce.ecommerce_web.dto.CartResponse;
import com.ecommerce.ecommerce_web.exception.InvalidInputException;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_web.exception.UnauthorizedException;
import com.ecommerce.ecommerce_web.model.CartItem;
import com.ecommerce.ecommerce_web.model.Product;
import com.ecommerce.ecommerce_web.repository.CartRepository;
import com.ecommerce.ecommerce_web.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@DisplayName("Cart Controller Tests")
class CartControllerTest {

    private final CartRepository cartRepository = mock(CartRepository.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);

    private final CartController controller =
            new CartController(cartRepository, productRepository, userRepository);

    private final User user = new User();

    private final Authentication authentication =
            new UsernamePasswordAuthenticationToken(
                    "buyer@example.com",
                    "unused",
                    List.of()
            );

    @BeforeEach
    void setUp() {
        user.setId(1L);
        user.setEmail("buyer@example.com");

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));
    }

    @Test
    @DisplayName("Should return cart items with product details and calculated total")
    void cartResponseContainsOnlyProductFieldsAndTotals() {

        Product product = new Product();
        product.setId(11L);
        product.setName("Keyboard");
        product.setDescription("Mechanical keyboard");
        product.setPrice(49.5);
        product.setImage("keyboard.png");
        product.setImageType("image/png");

        CartItem item = new CartItem(user, product, 2);
        item.setId(7L);

        when(cartRepository.findByUser(user))
                .thenReturn(List.of(item));

        CartResponse response = controller.viewCart(authentication);

        assertEquals(1, response.items().size());
        assertEquals(7L, response.items().get(0).itemId());
        assertEquals(11L, response.items().get(0).productId());
        assertEquals(2, response.items().get(0).quantity());
        assertEquals(99.0, response.total());
    }

    @Test
    @DisplayName("Should reject non-positive quantities when adding an item to the cart")
    void addRejectsNonPositiveQuantities() {

        assertThrows(
                InvalidInputException.class,
                () -> controller.addToCart(11L, 0, authentication)
        );
    }

    @Test
    @DisplayName("Should reject cart operations when the user is not authenticated")
    void addRequiresAnAuthenticatedUser() {

        assertThrows(
                UnauthorizedException.class,
                () -> controller.addToCart(11L, 1, null)
        );
    }

    @Test
    @DisplayName("Should prevent users from modifying another user's cart items")
    void cannotModifyAnotherUsersCartItem() {

        User otherUser = new User();
        otherUser.setId(2L);

        CartItem item = new CartItem(otherUser, new Product(), 1);

        when(cartRepository.findById(7L))
                .thenReturn(Optional.of(item));

        assertThrows(
                ResourceNotFoundException.class,
                () -> controller.removeFromCart(7L, authentication)
        );

        verify(cartRepository, never()).delete(item);
    }
}