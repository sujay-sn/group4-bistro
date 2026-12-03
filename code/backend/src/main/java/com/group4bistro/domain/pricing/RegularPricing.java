package com.group4bistro.domain.pricing;

/**
 * Strategy pattern: concrete strategy.
 *
 * Normal pricing with no discount: the amount due is the subtotal.
 */
public class RegularPricing implements PricingStrategy {

    @Override
    public String getName() {
        return "Regular price";
    }

    @Override
    public double apply(double subtotal) {
        return subtotal;
    }
}
