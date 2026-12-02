package edu.neu.csye6300.domain.payment;

/**
 * SHARED CONTRACT. Owner: Thejashvi (Milestone 1).
 *
 * Outcome of a payment attempt, in our own clean format regardless of which
 * payment system handled it.
 */
public record PaymentResult(boolean success, String transactionId, String message) {
}