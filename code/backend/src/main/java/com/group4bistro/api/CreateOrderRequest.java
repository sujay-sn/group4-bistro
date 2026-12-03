package com.group4bistro.api;

import java.util.List;

/**
 * JSON body for POST /api/orders.
 */
public record CreateOrderRequest(
        int tableNumber,
        String customerName,
        String notes,
        List<OrderItemRequest> items) {
}
