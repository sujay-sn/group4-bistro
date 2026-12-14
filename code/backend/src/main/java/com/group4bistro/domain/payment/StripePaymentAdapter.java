package com.group4bistro.domain.payment;

/**
 * Adapter pattern: a second adapter for the same target interface.
 *
 * StripePaymentAdapter IS-A PaymentProcessor and HAS-A StripePaymentIntents
 * (the adaptee). It turns the clean pay(orderId, amount) call into what Stripe
 * expects: the amount in cents, a currency, the customer's card, and an
 * idempotency key so a repeated request never charges the card twice. It then
 * turns Stripe's PaymentIntent status or error back into a PaymentResult.
 * Checkout cannot tell it apart from the POS terminal adapter.
 *
 * One adapter is made per card payment, because it carries the card the
 * customer entered (a Stripe payment method id; the card number itself never
 * reaches this server).
 */
public class StripePaymentAdapter implements PaymentProcessor {

    public static final String CURRENCY = "usd";

    private final StripePaymentIntents stripe;
    private final String paymentMethodId;

    public StripePaymentAdapter(StripePaymentIntents stripe, String paymentMethodId) {
        if (stripe == null) {
            throw new IllegalArgumentException("Stripe is required");
        }
        if (paymentMethodId == null || paymentMethodId.isBlank()) {
            throw new IllegalArgumentException("A card is required to pay by card");
        }
        this.stripe = stripe;
        this.paymentMethodId = paymentMethodId;
    }

    @Override
    public PaymentResult pay(String orderId, double amount) {
        long amountInCents = Math.round(amount * 100);
        String idempotencyKey = "bistro-" + orderId + "-" + paymentMethodId + "-" + amountInCents;
        StripeIntent intent = stripe.createAndConfirm(amountInCents, CURRENCY, paymentMethodId, orderId,
                idempotencyKey);
        return toResult(intent);
    }

    /** Translates Stripe's answer into our PaymentResult. */
    public static PaymentResult toResult(StripeIntent intent) {
        if (intent == null) {
            return new PaymentResult(false, null, "Card payment failed: no answer from Stripe");
        }
        if (intent.errorMessage() != null) {
            String prefix = "card_error".equals(intent.errorType()) ? "Declined: " : "Card payment failed: ";
            return new PaymentResult(false, intent.id(), prefix + withoutFinalPeriod(intent.errorMessage()));
        }
        String status = intent.status() == null ? "" : intent.status();
        return switch (status) {
            case "succeeded" -> new PaymentResult(true, intent.id(), "Approved");
            case "requires_action" -> new PaymentResult(false, intent.id(),
                    "Declined: this card needs extra verification (3D Secure), which this checkout does not support."
                            + " Try another card");
            case "processing" -> new PaymentResult(false, intent.id(),
                    "The payment is still processing. Check the Stripe dashboard before trying again");
            default -> new PaymentResult(false, intent.id(), "Declined: Stripe returned status " + status);
        };
    }

    private static String withoutFinalPeriod(String message) {
        String trimmed = message.trim();
        return trimmed.endsWith(".") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }
}
