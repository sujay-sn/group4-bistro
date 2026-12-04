package com.group4bistro.domain.pricing;

/**
 * Strategy pattern: concrete strategy.
 *
 * Happy hour pricing: 20% off the subtotal, rounded to the nearest cent.
 */
public class HappyHourPricing implements PricingStrategy {

    private static final double DISCOUNT = 0.20;

    @Override
    public String getName() {
        return "Happy hour (20% off)";
    }

    @Override
    public double apply(double subtotal) {
        return roundToCents(subtotal * (1 - DISCOUNT));
    }

    private static double roundToCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
