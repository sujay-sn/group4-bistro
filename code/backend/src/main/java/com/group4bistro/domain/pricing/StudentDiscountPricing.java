package com.group4bistro.domain.pricing;

/**
 * Strategy pattern: concrete strategy.
 *
 * Student pricing: 10% off the subtotal, rounded to the nearest cent.
 */
public class StudentDiscountPricing implements PricingStrategy {

    private static final double DISCOUNT = 0.10;

    @Override
    public String getName() {
        return "Student discount (10% off)";
    }

    @Override
    public double apply(double subtotal) {
        return roundToCents(subtotal * (1 - DISCOUNT));
    }

    private static double roundToCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
