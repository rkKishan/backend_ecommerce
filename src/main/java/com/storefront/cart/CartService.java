package com.storefront.cart;

import com.storefront.cart.dto.AddItemRequest;
import com.storefront.cart.dto.CartItemResponse;
import com.storefront.cart.dto.CartResponse;
import com.storefront.common.NotFoundException;
import com.storefront.product.Product;
import com.storefront.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getOrCreate(String sessionId) {
        return toResponse(findOrCreateCart(sessionId));
    }

    @Transactional
    public CartResponse addItem(String sessionId, AddItemRequest request) {
        Cart cart = findOrCreateCart(sessionId);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + request.productId()));

        cart.getItems().stream()
                .filter(item -> item.getProductId().equals(product.getId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + request.quantity()),
                        () -> cart.getItems().add(new CartItem(cart, product.getId(), request.quantity()))
                );

        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(String sessionId, Long productId, int quantity) {
        Cart cart = findOrCreateCart(sessionId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Item not in cart: " + productId));
        item.setQuantity(quantity);
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String sessionId, Long productId) {
        Cart cart = findOrCreateCart(sessionId);
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public void clear(String sessionId) {
        Cart cart = findOrCreateCart(sessionId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public Cart findOrCreateCart(String sessionId) {
        return cartRepository.findBySessionId(sessionId)
                .orElseGet(() -> cartRepository.save(new Cart(sessionId)));
    }

    private CartResponse toResponse(Cart cart) {
        if (cart.getItems().isEmpty()) {
            return new CartResponse(cart.getId(), List.of(), BigDecimal.ZERO);
        }

        List<Long> productIds = cart.getItems().stream().map(CartItem::getProductId).toList();
        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(java.util.stream.Collectors.toMap(Product::getId, p -> p));

        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> {
                    Product product = products.get(item.getProductId());
                    BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(
                            item.getProductId(), product.getTitle(), product.getImageUrl(),
                            product.getPrice(), item.getQuantity(), lineTotal
                    );
                })
                .toList();

        BigDecimal subtotal = items.stream().map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), items, subtotal);
    }
}
