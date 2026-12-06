package com.group4bistro.domain.checkout;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.pricing.HappyHourPricing;
import com.group4bistro.domain.pricing.RegularPricing;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckoutProcessTests {

    private final PaymentProcessor terminal = new PosTerminalAdapter(new LegacyPosTerminal());

    private static OrderItem item(String description, double price) {
        return new OrderItem() {
            @Override
            public String getDescription() {
                return description;
            }

            @Override
            public double getPrice() {
                return price;
            }
        };
    }

    /** Cheeseburger, lemonade and lava cake: subtotal $28.25, moved on to SERVED. */
    private static Order servedOrder() {
        Order order = new Order("ORD-2001", 7, "Priya",
                List.of(item("Classic Cheeseburger", 15.25), item("Fresh Lemonade", 4.50),
                        item("Chocolate Lava Cake", 8.50)), "");
        order.advance();
        order.advance();
        order.advance();
        return order;
    }

    @Test
    public void dineInAddsATenPercentServiceChargeAfterPricing() {
        Receipt receipt = new DineInCheckout(terminal).checkout(servedOrder(), new HappyHourPricing());
        assertEquals("Dine-in", receipt.orderType());
        assertEquals(28.25, receipt.subtotal(), 0.001);
        assertEquals(22.60, receipt.afterPricing(), 0.001);
        assertEquals(2.26, receipt.orderTypeCharge(), 0.001);
        assertEquals(24.86, receipt.amountDue(), 0.001);
        assertTrue(receipt.payment().success());
    }

    @Test
    public void takeoutAddsAFlatPackagingFee() {
        Receipt receipt = new TakeoutCheckout(terminal).checkout(servedOrder(), new RegularPricing());
        assertEquals("Takeout", receipt.orderType());
        assertEquals(1.00, receipt.orderTypeCharge(), 0.001);
        assertEquals(29.25, receipt.amountDue(), 0.001);
    }

    @Test
    public void approvedPaymentMovesTheOrderToPaid() {
        Order order = servedOrder();
        Receipt receipt = new DineInCheckout(terminal).checkout(order, new RegularPricing());
        assertEquals("PAID", receipt.status());
        assertEquals("PAID", order.getState().getName());
    }

    @Test
    public void processorIsChargedTheAmountDue() {
        List<Double> charged = new ArrayList<>();
        PaymentProcessor recording = (orderId, amount) -> {
            charged.add(amount);
            return new PaymentResult(true, "TEST-1", "Approved");
        };
        new DineInCheckout(recording).checkout(servedOrder(), new HappyHourPricing());
        assertEquals(List.of(24.86), charged);
    }

    @Test
    public void declinedPaymentLeavesTheOrderServed() {
        PaymentProcessor declining = (orderId, amount) -> new PaymentResult(false, null, "Declined");
        Order order = servedOrder();
        Receipt receipt = new TakeoutCheckout(declining).checkout(order, new RegularPricing());
        assertFalse(receipt.payment().success());
        assertEquals("SERVED", receipt.status());
        assertEquals("SERVED", order.getState().getName());
    }

    @Test
    public void orderThatIsNotServedIsRefusedBeforeAnyPayment() {
        List<Double> charged = new ArrayList<>();
        PaymentProcessor recording = (orderId, amount) -> {
            charged.add(amount);
            return new PaymentResult(true, "TEST-1", "Approved");
        };
        Order placed = new Order("ORD-2002", 3, "Riley", List.of(item("Fresh Lemonade", 4.50)), "");
        assertThrows(IllegalStateException.class,
                () -> new DineInCheckout(recording).checkout(placed, new RegularPricing()));
        assertTrue(charged.isEmpty());
        assertEquals("PLACED", placed.getState().getName());
    }

    @Test
    public void paidOrderCannotBeCheckedOutAgain() {
        Order order = servedOrder();
        CheckoutProcess checkout = new DineInCheckout(terminal);
        checkout.checkout(order, new RegularPricing());
        assertThrows(IllegalStateException.class, () -> checkout.checkout(order, new RegularPricing()));
    }
}
