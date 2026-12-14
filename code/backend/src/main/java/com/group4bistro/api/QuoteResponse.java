package com.group4bistro.api;

/**
 * JSON shape for a checkout quote: every amount the checkout steps work out
 * before the payment, for showing the bill while options are being picked.
 */
public record QuoteResponse(
        String orderId,
        String orderType,
        double subtotal,
        String pricingStrategy,
        double afterPricing,
        String chargeDescription,
        double orderTypeCharge,
        double amountDue) {
}
