package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape returned by POST /api/orders and GET /api/orders/{orderId}.
 */
public record OrderResponse(
        String orderId,
        int tableNumber,
        String customerName,
        String notes,
        List<OrderLineResponse> items,
        double subtotal) {
}
