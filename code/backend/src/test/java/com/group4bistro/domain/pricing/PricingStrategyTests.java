package com.group4bistro.domain.pricing;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PricingStrategyTests {

    @Test
    public void regularPricingKeepsTheSubtotal() {
        assertEquals(28.25, new RegularPricing().apply(28.25), 0.001);
    }

    @Test
    public void happyHourTakesTwentyPercentOff() {
        assertEquals(20.60, new HappyHourPricing().apply(25.75), 0.001);
    }

    @Test
    public void studentDiscountTakesTenPercentOffAndRoundsToCents() {
        assertEquals(25.43, new StudentDiscountPricing().apply(28.25), 0.001);
    }

    @Test
    public void strategiesAreInterchangeableBehindTheInterface() {
        List<PricingStrategy> strategies = List.of(
                new RegularPricing(), new HappyHourPricing(), new StudentDiscountPricing());
        for (PricingStrategy strategy : strategies) {
            assertTrue(strategy.apply(40.00) <= 40.00, strategy.getName());
            assertFalse(strategy.getName().isBlank());
        }
    }
}
