package com.group4bistro.domain.payment;

/**
 * Stripe's answer to a payment request, in Stripe's own terms. On success it
 * carries the PaymentIntent id and status (e.g. "succeeded"); on failure the
 * error type (e.g. "card_error") and Stripe's message.
 */
public record StripeIntent(String id, String status, String errorType, String errorMessage) {
}
