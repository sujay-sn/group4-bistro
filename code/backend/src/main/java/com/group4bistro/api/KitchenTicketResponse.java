package com.group4bistro.api;

import java.util.List;
/**
 * JSON shape for one order in the kitchen queue: its id, its table, its
 * status, and the description of every item on it (add-ons included).
 */
public record KitchenTicketResponse(String orderId, int tableNumber, String status, List<String> items) {
}