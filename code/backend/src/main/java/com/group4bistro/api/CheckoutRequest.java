package com.group4bistro.api;

/**
 * JSON body for POST /api/checkout, e.g.
 * { "orderId": "ORD-1001", "orderType": "TAKEOUT", "pricingStrategy": "HAPPY_HOUR" }.
 *
 * paymentMethod is "POS" (the default when left out) or "CARD". A card payment
 * also sends cardPaymentMethodId, the "pm_..." id Stripe.js created in the
 * browser; the card number itself never reaches the server.
 */
public record CheckoutRequest(String orderId, String orderType, String pricingStrategy,
        String paymentMethod, String cardPaymentMethodId) {
}
