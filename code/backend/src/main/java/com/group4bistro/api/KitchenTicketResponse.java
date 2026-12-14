package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape for one order in the kitchen queue: its id, its table, its
 * status, the next move and who may make it (as in OrderResponse), the notes
 * for the kitchen, when it was sent (ISO-8601, or null if unknown), the
 * description of every item on it (add-ons included), and the same items as
 * lines with each add-on separate.
 */
public record KitchenTicketResponse(String orderId, int tableNumber, String status, String nextStep,
        List<String> nextStepRoles, String notes, String sentAt, List<String> items,
        List<OrderLineResponse> lines) {
}
