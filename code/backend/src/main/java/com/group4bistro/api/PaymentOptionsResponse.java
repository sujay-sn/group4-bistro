package com.group4bistro.api;

/**
 * JSON shape for GET /api/checkout/payment-options: whether card payments are
 * on, and the Stripe publishable key the browser needs to show the card field
 * (null when card payments are off). The publishable key is meant to be public.
 */
public record PaymentOptionsResponse(boolean cardEnabled, String publishableKey) {
}
