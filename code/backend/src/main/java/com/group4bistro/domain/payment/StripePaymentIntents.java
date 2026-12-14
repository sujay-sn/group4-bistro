package com.group4bistro.domain.payment;

/**
 * Adapter pattern: the adaptee's interface, Stripe's PaymentIntents API.
 *
 * This is how Stripe wants to be called: an amount in cents, a currency, the
 * customer's card as a payment method id, and an idempotency key. It answers
 * with a PaymentIntent status or an error, not a PaymentResult. The real
 * implementation calls Stripe over HTTPS; tests and the demo use stand-ins.
 */
public interface StripePaymentIntents {

    /**
     * Creates a PaymentIntent for the card and confirms it in the same request,
     * so the card is charged straight away when Stripe approves it.
     */
    StripeIntent createAndConfirm(long amountInCents, String currency, String paymentMethodId,
            String orderId, String idempotencyKey);
}
