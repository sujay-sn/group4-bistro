package com.group4bistro.api;

/**
 * JSON shape for a checkout receipt: every amount from the checkout steps,
 * the order's status afterwards, and the payment outcome.
 */
public record ReceiptResponse(
        String orderId,
        String orderType,
        double subtotal,
        String pricingStrategy,
        double afterPricing,
        String chargeDescription,
        double orderTypeCharge,
        double amountDue,
        String status,
        PaymentResponse payment) {

    /** JSON shape for the payment part of a receipt. */
    public record PaymentResponse(boolean success, String transactionId, String message) {
    }
}
