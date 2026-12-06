package com.group4bistro.domain.checkout;

import com.group4bistro.domain.payment.PaymentProcessor;

/**
 * Template Method pattern: concrete class.
 *
 * Dine-in orders add a 10% service charge on the amount after pricing.
 */
public class DineInCheckout extends CheckoutProcess {

    private static final double SERVICE_CHARGE_RATE = 0.10;

    public DineInCheckout(PaymentProcessor paymentProcessor) {
        super(paymentProcessor);
    }

    @Override
    public String getOrderTypeName() {
        return "Dine-in";
    }

    @Override
    public String getChargeDescription() {
        return "Service charge (10%)";
    }

    @Override
    public double orderTypeCharge(double amountAfterPricing) {
        return amountAfterPricing * SERVICE_CHARGE_RATE;
    }
}
