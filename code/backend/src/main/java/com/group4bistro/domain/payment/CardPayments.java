package com.group4bistro.domain.payment;

/**
 * Hands out a PaymentProcessor for one card payment. When card payments are
 * not set up (no Stripe test key on this server), checkout still works through
 * the POS terminal, and paying by card is refused with a clear message.
 */
public interface CardPayments {

    boolean isEnabled();

    /**
     * A processor that charges the given card (a Stripe payment method id, e.g. "pm_...").
     *
     * @throws IllegalStateException if card payments are not set up
     */
    PaymentProcessor forPaymentMethod(String paymentMethodId);

    /** Card payments switched off. */
    static CardPayments disabled() {
        return new CardPayments() {
            @Override
            public boolean isEnabled() {
                return false;
            }

            @Override
            public PaymentProcessor forPaymentMethod(String paymentMethodId) {
                throw new IllegalStateException("Card payments are not set up on this server");
            }
        };
    }
}
