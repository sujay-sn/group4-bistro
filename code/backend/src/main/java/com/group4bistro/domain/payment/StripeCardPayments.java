package com.group4bistro.domain.payment;

/**
 * Card payments through Stripe: each card payment gets its own
 * StripePaymentAdapter in front of the same Stripe connection.
 */
public class StripeCardPayments implements CardPayments {

    private final StripePaymentIntents stripe;

    public StripeCardPayments(StripePaymentIntents stripe) {
        if (stripe == null) {
            throw new IllegalArgumentException("Stripe is required");
        }
        this.stripe = stripe;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public PaymentProcessor forPaymentMethod(String paymentMethodId) {
        return new StripePaymentAdapter(stripe, paymentMethodId);
    }
}
