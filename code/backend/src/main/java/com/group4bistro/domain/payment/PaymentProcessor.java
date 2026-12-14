package com.group4bistro.domain.payment;

/**
 * Adapter pattern: the target interface our code talks to. Two adaptees sit
 * behind it, each with its own awkward API: the legacy POS terminal (cents and
 * status codes) and Stripe's PaymentIntents API. PosTerminalAdapter and
 * StripePaymentAdapter each IS-A PaymentProcessor and HAS-A adaptee,
 * translating between the two, so checkout never knows which one it is using.
 */
public interface PaymentProcessor {

    PaymentResult pay(String orderId, double amount);
}