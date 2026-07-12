package com.storefront.cart;

import com.storefront.cart.dto.AddItemRequest;
import com.storefront.cart.dto.CartResponse;
import com.storefront.cart.dto.UpdateQuantityRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Cart is identified by an opaque session id supplied by the frontend (generated
 * client-side and persisted in localStorage) rather than a login — keeps checkout
 * usable for guests, matching how the rest of this demo skips full auth.
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get(@RequestHeader("X-Session-Id") String sessionId) {
        return cartService.getOrCreate(sessionId);
    }

    @PostMapping("/items")
    public CartResponse addItem(@RequestHeader("X-Session-Id") String sessionId,
                                 @Valid @RequestBody AddItemRequest request) {
        return cartService.addItem(sessionId, request);
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateQuantity(@RequestHeader("X-Session-Id") String sessionId,
                                        @PathVariable Long productId,
                                        @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(sessionId, productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(@RequestHeader("X-Session-Id") String sessionId,
                                    @PathVariable Long productId) {
        return cartService.removeItem(sessionId, productId);
    }

    @DeleteMapping
    public void clear(@RequestHeader("X-Session-Id") String sessionId) {
        cartService.clear(sessionId);
    }
}
