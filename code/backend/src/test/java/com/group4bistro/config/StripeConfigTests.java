package com.group4bistro.config;

import com.group4bistro.domain.payment.StripeIntent;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StripeConfigTests {

    @Test
    public void cardPaymentsAreOffWithoutAKey() {
        assertFalse(StripeConfig.cardPaymentsFor("").isEnabled());
        assertFalse(StripeConfig.cardPaymentsFor(null).isEnabled());
    }

    @Test
    public void liveKeysAreRefusedSoNoRealCardIsCharged() {
        assertFalse(StripeConfig.cardPaymentsFor("sk_live_123").isEnabled());
        assertFalse(StripeConfig.isTestPublishableKey("pk_live_123"));
    }

    @Test
    public void testKeysTurnCardPaymentsOn() {
        assertTrue(StripeConfig.cardPaymentsFor("sk_test_123").isEnabled());
        assertTrue(StripeConfig.isTestPublishableKey("pk_test_123"));
    }

    @Test
    public void stripeSuccessAnswerIsRead() {
        StripeIntent intent = StripeRestClient.toIntent(Map.of("id", "pi_123", "status", "succeeded"));
        assertEquals("pi_123", intent.id());
        assertEquals("succeeded", intent.status());
        assertNull(intent.errorMessage());
    }

    @Test
    public void stripeErrorAnswerIsRead() {
        StripeIntent intent = StripeRestClient.toIntent(Map.of("error", Map.of(
                "type", "card_error",
                "message", "Your card was declined.",
                "payment_intent", Map.of("id", "pi_456"))));
        assertEquals("pi_456", intent.id());
        assertEquals("card_error", intent.errorType());
        assertEquals("Your card was declined.", intent.errorMessage());
    }
}
