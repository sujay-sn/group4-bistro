package com.group4bistro.domain.payment;

/**
 * Adapter pattern: the adaptee.
 *
 * Stands in for an old POS card terminal we cannot change. Its API does not
 * match our PaymentProcessor interface: it takes amounts in cents, answers
 * with a numeric status code instead of a result object, and hands out the
 * authorization code through a separate call.
 */
public class LegacyPosTerminal {

    public static final int STATUS_APPROVED = 0;
    public static final int STATUS_INVALID_REQUEST = 12;
    public static final int STATUS_INVALID_AMOUNT = 13;
    public static final int STATUS_LIMIT_EXCEEDED = 61;

    /** The terminal declines any single charge above this amount ($500.00). */
    public static final long MAX_CHARGE_CENTS = 50_000;

    private int nextAuthNumber = 48213;
    private String lastAuthCode = "";

    /**
     * Charges the card. Returns a status code; after an approval, read the
     * authorization code with getLastAuthCode().
     */
    public int processTransaction(String reference, long amountInCents) {
        lastAuthCode = "";
        if (reference == null || reference.isBlank()) {
            return STATUS_INVALID_REQUEST;
        }
        if (amountInCents <= 0) {
            return STATUS_INVALID_AMOUNT;
        }
        if (amountInCents > MAX_CHARGE_CENTS) {
            return STATUS_LIMIT_EXCEEDED;
        }
        lastAuthCode = "POS-" + nextAuthNumber;
        nextAuthNumber++;
        return STATUS_APPROVED;
    }

    /** Authorization code of the last approved charge, or an empty string. */
    public String getLastAuthCode() {
        return lastAuthCode;
    }
}
