package com.group4bistro.domain.payment;

/**
 * Adapter pattern: the adapter.
 *
 * IS-A PaymentProcessor (the target our code talks to) and HAS-A
 * LegacyPosTerminal (the adaptee). It converts dollars to cents on the way
 * in, and turns the terminal's status code and separate auth code into one
 * PaymentResult on the way out.
 */
public class PosTerminalAdapter implements PaymentProcessor {

    private final LegacyPosTerminal terminal;

    public PosTerminalAdapter(LegacyPosTerminal terminal) {
        this.terminal = terminal;
    }

    @Override
    public PaymentResult pay(String orderId, double amount) {
        long amountInCents = Math.round(amount * 100);
        int status = terminal.processTransaction(orderId, amountInCents);
        if (status == LegacyPosTerminal.STATUS_APPROVED) {
            return new PaymentResult(true, terminal.getLastAuthCode(), "Approved");
        }
        return new PaymentResult(false, null, describe(status));
    }

    private String describe(int status) {
        return switch (status) {
            case LegacyPosTerminal.STATUS_INVALID_REQUEST -> "Declined: missing order reference";
            case LegacyPosTerminal.STATUS_INVALID_AMOUNT -> "Declined: amount must be more than zero";
            case LegacyPosTerminal.STATUS_LIMIT_EXCEEDED -> "Declined: amount is over the terminal limit";
            default -> "Declined: terminal status " + status;
        };
    }
}
