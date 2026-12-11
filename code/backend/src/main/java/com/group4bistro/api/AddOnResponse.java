package com.group4bistro.api;

/**
 * JSON shape for one add-on in GET /api/orders/add-ons: the code to send when
 * ordering, the name shown on the item, and what it adds to the price.
 */
public record AddOnResponse(String code, String label, double price) {
}
