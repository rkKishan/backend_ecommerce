package com.storefront.order.dto;

import com.storefront.order.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        String shippingName,
        String shippingAddress,
        List<OrderItemResponse> items
) {
    public record OrderItemResponse(Long productId, Integer quantity, BigDecimal unitPrice) {
    }
}
