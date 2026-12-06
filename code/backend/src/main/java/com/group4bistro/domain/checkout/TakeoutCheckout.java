package com.group4bistro.domain.checkout;

import com.group4bistro.domain.payment.PaymentProcessor;

/**
 * Template Method pattern: concrete class.
 *
 * Takeout orders add a flat $1.00 packaging fee instead of a service charge.
 */
public class TakeoutCheckout extends CheckoutProcess {

    private static final double PACKAGING_FEE = 1.00;

    public TakeoutCheckout(PaymentProcessor paymentProcessor) {
        super(paymentProcessor);
    }

    @Override
    public String getOrderTypeName() {
        return "Takeout";
    }

    @Override
    public String getChargeDescription() {
        return "Packaging fee";
    }

    @Override
    public double orderTypeCharge(double amountAfterPricing) {
        return PACKAGING_FEE;
    }
}
