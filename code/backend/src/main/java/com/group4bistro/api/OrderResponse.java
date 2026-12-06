package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape returned by POST /api/orders, GET /api/orders/{orderId} and
 * POST /api/orders/{orderId}/advance. status is the name of the current state.
 */
public record OrderResponse(
        String orderId,
        String status,
        int tableNumber,
        String customerName,
        String notes,
        List<OrderLineResponse> items,
        double subtotal) {
}
