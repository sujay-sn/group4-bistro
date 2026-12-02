package edu.neu.csye6300.domain.pricing;

/**
 * SHARED CONTRACT. Owner: Thejashvi (Milestone 1).
 *
 * Strategy pattern: interchangeable ways to turn an order subtotal into the
 * amount due (regular, happy hour, student discount, ...), swapped at runtime.
 */
public interface PricingStrategy {

    /** Display name, e.g. "Happy hour (20% off)". */
    String getName();

    /** Returns the amount due for the given subtotal. */
    double apply(double subtotal);
}