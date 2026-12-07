package com.group4bistro.api;

import java.util.List;

/**
 * JSON data of one live kitchen update: what happened (an OrderEvent name, or
 * CONNECTED for the first message), the order it happened to, and the whole
 * kitchen queue afterwards, so a screen can simply redraw from it.
 */
public record KitchenStreamEvent(String event, String orderId, Integer tableNumber, String status,
        List<KitchenTicketResponse> orders) {
}