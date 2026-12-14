package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape returned by POST /api/orders, GET /api/orders/{orderId} and
 * POST /api/orders/{orderId}/advance. status is the name of the current state.
 * nextStep names the move POST /advance would make from it (e.g. "start cooking"),
 * and nextStepRoles lists the staff roles allowed to make it; nextStep is null and
 * nextStepRoles empty when no plain advance is allowed (SERVED, PAID, CANCELLED).
 */
public record OrderResponse(
        String orderId,
        String status,
        String nextStep,
        List<String> nextStepRoles,
        int tableNumber,
        String customerName,
        String notes,
        List<OrderLineResponse> items,
        double subtotal) {
}
