package com.storefront.order;

import com.storefront.cart.Cart;
import com.storefront.cart.CartRepository;
import com.storefront.cart.CartService;
import com.storefront.common.NotFoundException;
import com.storefront.order.dto.CheckoutRequest;
import com.storefront.order.dto.OrderResponse;
import com.storefront.product.Product;
import com.storefront.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Mock checkout: no real payment gateway is called. An order is created directly
 * from the cart contents at current product prices and the cart is cleared —
 * enough to demonstrate the order-processing data flow without wiring Stripe/etc.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                         CartService cartService, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartService = cartService;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse checkout(String sessionId, CheckoutRequest request) {
        Cart cart = cartService.findOrCreateCart(sessionId);
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        List<Long> productIds = cart.getItems().stream().map(i -> i.getProductId()).toList();
        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(java.util.stream.Collectors.toMap(Product::getId, p -> p));

        Order order = new Order();
        order.setShippingName(request.shippingName());
        order.setShippingAddress(request.shippingAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (var item : cart.getItems()) {
            Product product = products.get(item.getProductId());
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(lineTotal);
            order.getItems().add(new OrderItem(order, product.getId(), item.getQuantity(), product.getPrice()));
        }
        order.setTotalAmount(total);
        orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderResponse.OrderItemResponse(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalAmount(),
                order.getShippingName(), order.getShippingAddress(), items);
    }
}
