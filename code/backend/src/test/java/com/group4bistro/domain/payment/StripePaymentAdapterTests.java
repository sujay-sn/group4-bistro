package com.group4bistro.domain.payment;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StripePaymentAdapterTests {

    private final List<String> calls = new ArrayList<>();

    /** A stand-in for Stripe that records each call and answers with the given intent. */
    private StripePaymentIntents stripeAnswering(StripeIntent answer) {
        return (amountInCents, currency, paymentMethodId, orderId, idempotencyKey) -> {
            calls.add(amountInCents + " " + currency + " " + paymentMethodId + " " + orderId + " " + idempotencyKey);
            return answer;
        };
    }

    @Test
    public void approvedPaymentReturnsThePaymentIntentId() {
        PaymentProcessor card = new StripePaymentAdapter(
                stripeAnswering(new StripeIntent("pi_123", "succeeded", null, null)), "pm_card_visa");
        PaymentResult result = card.pay("ORD-1001", 24.86);
        assertTrue(result.success());
        assertEquals("pi_123", result.transactionId());
        assertEquals("Approved", result.message());
    }

    @Test
    public void adapterSendsCentsTheCardAndAnIdempotencyKey() {
        new StripePaymentAdapter(stripeAnswering(new StripeIntent("pi_1", "succeeded", null, null)), "pm_card_visa")
                .pay("ORD-1001", 24.86);
        assertEquals(List.of("2486 usd pm_card_visa ORD-1001 bistro-ORD-1001-pm_card_visa-2486"), calls);
    }

    @Test
    public void declinedCardBecomesAFailedPaymentWithStripesReason() {
        PaymentProcessor card = new StripePaymentAdapter(
                stripeAnswering(new StripeIntent(null, null, "card_error", "Your card was declined.")),
                "pm_card_chargeDeclined");
        PaymentResult result = card.pay("ORD-1001", 24.86);
        assertFalse(result.success());
        assertEquals("Declined: Your card was declined", result.message());
    }

    @Test
    public void otherStripeErrorsAreNotCalledDeclines() {
        PaymentResult result = StripePaymentAdapter.toResult(
                new StripeIntent(null, null, "api_connection_error", "Could not reach Stripe"));
        assertFalse(result.success());
        assertEquals("Card payment failed: Could not reach Stripe", result.message());
    }

    @Test
    public void cardNeedingExtraVerificationIsNotApproved() {
        PaymentResult result = StripePaymentAdapter.toResult(new StripeIntent("pi_3ds", "requires_action", null, null));
        assertFalse(result.success());
        assertTrue(result.message().contains("3D Secure"));
    }

    @Test
    public void aCardIsRequired() {
        StripePaymentIntents stripe = stripeAnswering(new StripeIntent("pi_1", "succeeded", null, null));
        assertThrows(IllegalArgumentException.class, () -> new StripePaymentAdapter(stripe, " "));
    }
}
