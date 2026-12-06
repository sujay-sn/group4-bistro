package com.group4bistro.domain.checkout;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.ServedState;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.pricing.PricingStrategy;

/**
 * Template Method pattern: the abstract class.
 *
 * checkout(...) is the template method. It is final, so every checkout runs
 * the same steps in the same order: make sure the order has been served, take
 * the subtotal, apply the pricing strategy, add the order-type charge, pay
 * through the PaymentProcessor, mark the order paid if the payment went
 * through, and build the receipt. Subclasses fill in only the steps that
 * differ by order type: its name, what its charge is for, and how much it is.
 */
public abstract class CheckoutProcess {

    private final PaymentProcessor paymentProcessor;

    public CheckoutProcess(PaymentProcessor paymentProcessor) {
        if (paymentProcessor == null) {
            throw new IllegalArgumentException("A payment processor is required");
        }
        this.paymentProcessor = paymentProcessor;
    }

    /**
     * The template method: the fixed checkout algorithm.
     *
     * @throws IllegalStateException if the order has not been served yet or is already paid;
     *         nothing is charged in that case
     */
    public final Receipt checkout(Order order, PricingStrategy pricing) {
        if (order == null || pricing == null) {
            throw new IllegalArgumentException("An order and a pricing strategy are required");
        }
        requireServed(order);
        double subtotal = roundToCents(order.getSubtotal());
        double afterPricing = roundToCents(pricing.apply(subtotal));
        double charge = roundToCents(orderTypeCharge(afterPricing));
        double amountDue = roundToCents(afterPricing + charge);
        PaymentResult payment = paymentProcessor.pay(order.getId(), amountDue);
        if (payment.success()) {
            order.advance();
        }
        return new Receipt(order.getId(), getOrderTypeName(), subtotal, pricing.getName(), afterPricing,
                getChargeDescription(), charge, amountDue, payment, order.getState().getName());
    }

    /** Name of the order type shown on the receipt, e.g. "Dine-in". */
    public abstract String getOrderTypeName();

    /** What the order-type charge is for, e.g. "Service charge (10%)". */
    public abstract String getChargeDescription();

    /** The extra charge for this order type, given the amount after pricing. */
    public abstract double orderTypeCharge(double amountAfterPricing);

    private void requireServed(Order order) {
        if (!(order.getState() instanceof ServedState)) {
            throw new IllegalStateException("Cannot check out order " + order.getId() + " while it is "
                    + order.getState().getName() + "; it must be SERVED first");
        }
    }

    private static double roundToCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
