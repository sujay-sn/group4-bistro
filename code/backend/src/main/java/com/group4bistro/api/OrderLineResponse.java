package com.group4bistro.api;

/**
 * JSON shape for one item on an order, add-ons included in the description and price.
 */
public record OrderLineResponse(String description, double price) {
}
