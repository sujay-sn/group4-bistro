package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape returned by every kitchen endpoint: { "orders": [ ... ] },
 * in the order the tickets reached the kitchen.
 */
public record KitchenQueueResponse(List<KitchenTicketResponse> orders) {
}