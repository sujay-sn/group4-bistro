package com.group4bistro.domain.checkout;

import com.group4bistro.domain.payment.PaymentResult;

/**
 * What a checkout produces: every amount the template method worked out, the
 * payment outcome, and the order's status afterwards (PAID when approved).
 */
public record Receipt(
        String orderId,
        String orderType,
        double subtotal,
        String pricingStrategy,
        double afterPricing,
        String chargeDescription,
        double orderTypeCharge,
        double amountDue,
        PaymentResult payment,
        String status) {
}
