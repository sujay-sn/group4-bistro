package com.group4bistro.domain.payment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PosTerminalAdapterTests {

    private final PaymentProcessor processor = new PosTerminalAdapter(new LegacyPosTerminal());

    @Test
    public void approvedPaymentReturnsTheTerminalAuthCode() {
        PaymentResult result = processor.pay("ORD-1001", 20.60);
        assertTrue(result.success());
        assertTrue(result.transactionId().startsWith("POS-"));
        assertEquals("Approved", result.message());
    }

    @Test
    public void adapterSendsTheAmountInCents() {
        long[] seenCents = new long[1];
        LegacyPosTerminal recordingTerminal = new LegacyPosTerminal() {
            @Override
            public int processTransaction(String reference, long amountInCents) {
                seenCents[0] = amountInCents;
                return super.processTransaction(reference, amountInCents);
            }
        };
        new PosTerminalAdapter(recordingTerminal).pay("ORD-1001", 20.60);
        assertEquals(2060, seenCents[0]);
    }

    @Test
    public void amountOverTheTerminalLimitIsDeclined() {
        PaymentResult result = processor.pay("ORD-1002", 750.00);
        assertFalse(result.success());
        assertNull(result.transactionId());
        assertEquals("Declined: amount is over the terminal limit", result.message());
    }

    @Test
    public void zeroAmountIsDeclined() {
        PaymentResult result = processor.pay("ORD-1003", 0);
        assertFalse(result.success());
        assertEquals("Declined: amount must be more than zero", result.message());
    }
}
