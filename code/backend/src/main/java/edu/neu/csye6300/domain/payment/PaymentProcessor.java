package edu.neu.csye6300.domain.payment;

/**
 * SHARED CONTRACT. Owner: Thejashvi (Milestone 1).
 *
 * Adapter pattern: the target interface our code talks to. The legacy POS
 * terminal (the adaptee) has an awkward API; the POS adapter IS-A
 * PaymentProcessor and HAS-A legacy terminal, translating between the two.
 */
public interface PaymentProcessor {

    PaymentResult pay(String orderId, double amount);
}