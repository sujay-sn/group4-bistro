package com.group4bistro.domain.checkout;

/**
 * What an order will cost at checkout, before anything is paid: every amount
 * the template method works out up to the payment step. The waiter screen
 * shows it while the order type and pricing strategy are being picked.
 */
public record Quote(
        String orderId,
        String orderType,
        double subtotal,
        String pricingStrategy,
        double afterPricing,
        String chargeDescription,
        double orderTypeCharge,
        double amountDue) {
}
