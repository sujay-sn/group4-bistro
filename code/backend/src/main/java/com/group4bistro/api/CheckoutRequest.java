package com.group4bistro.api;

/**
 * JSON body for POST /api/checkout, e.g.
 * { "orderId": "ORD-1001", "orderType": "TAKEOUT", "pricingStrategy": "HAPPY_HOUR" }.
 */
public record CheckoutRequest(String orderId, String orderType, String pricingStrategy) {
}
