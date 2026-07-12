package com.storefront.order;

import com.storefront.order.dto.CheckoutRequest;
import com.storefront.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public OrderResponse checkout(@RequestHeader("X-Session-Id") String sessionId,
                                   @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(sessionId, request);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.get(id);
    }
}
