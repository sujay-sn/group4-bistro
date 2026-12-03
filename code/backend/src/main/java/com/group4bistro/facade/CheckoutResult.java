package com.group4bistro.facade;

import com.group4bistro.domain.payment.PaymentResult;

/**
 * What RestaurantFacade.checkout(...) returns: the subtotal, the pricing
 * strategy that was applied, the amount charged, and the payment outcome.
 *
 * Milestone 2 replaces this with the receipt built by the Template Method
 * checkout, which adds the order type and its charge.
 */
public record CheckoutResult(
        String orderId,
        double subtotal,
        String pricingStrategy,
        double amountDue,
        PaymentResult payment) {
}
