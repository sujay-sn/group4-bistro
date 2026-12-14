package com.group4bistro.facade;

import com.group4bistro.domain.checkout.Quote;
import com.group4bistro.domain.checkout.Receipt;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RestaurantFacadeCheckoutTests {

    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    /** Cheeseburger, lemonade and lava cake ($28.25), sent to the kitchen and moved on to SERVED. */
    private Order servedOrder() {
        Order order = facade.placeOrder(7, "Priya", "", List.of(
                new OrderLine("M203", List.of()), new OrderLine("B401", List.of()), new OrderLine("D301", List.of())));
        facade.sendToKitchen(order.getId());
        facade.advanceOrder(order.getId());
        facade.advanceOrder(order.getId());
        facade.advanceOrder(order.getId());
        return order;
    }

    @Test
    public void checkoutByIdPaysTheOrderAndSavesItAsPaid() {
        Order order = servedOrder();
        Receipt receipt = facade.checkout(order.getId(), "DINE_IN", "HAPPY_HOUR").orElseThrow();
        assertEquals(24.86, receipt.amountDue(), 0.001);
        assertTrue(receipt.payment().success());
        assertEquals("PAID", receipt.status());
        assertEquals("PAID", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void orderTypeAndStrategyKeysIgnoreCase() {
        Receipt receipt = facade.checkout(servedOrder().getId(), "takeout", "regular").orElseThrow();
        assertEquals("Takeout", receipt.orderType());
        assertEquals(29.25, receipt.amountDue(), 0.001);
    }

    @Test
    public void unknownOrderFindsNothing() {
        assertTrue(facade.checkout("ORD-0", "DINE_IN", "REGULAR").isEmpty());
    }

    @Test
    public void unknownOrderTypeOrStrategyIsRejected() {
        String orderId = servedOrder().getId();
        assertThrows(IllegalArgumentException.class, () -> facade.checkout(orderId, "DELIVERY", "REGULAR"));
        assertThrows(IllegalArgumentException.class, () -> facade.checkout(orderId, "DINE_IN", "FREE"));
        assertThrows(IllegalArgumentException.class, () -> facade.checkout(" ", "DINE_IN", "REGULAR"));
    }

    @Test
    public void orderMustBeServedBeforeCheckout() {
        Order order = facade.placeOrder(3, "Riley", "", List.of(new OrderLine("B401", List.of())));
        assertThrows(IllegalStateException.class, () -> facade.checkout(order.getId(), "DINE_IN", "REGULAR"));
        assertEquals("PLACED", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void orderTypesAreListedForTheCheckoutScreen() {
        assertEquals(List.of("DINE_IN", "TAKEOUT"), List.copyOf(facade.getCheckoutProcesses().keySet()));
    }

    @Test
    public void quoteShowsTheBillWithoutPaying() {
        Order order = servedOrder();
        Quote quote = facade.quote(order.getId(), "DINE_IN", "HAPPY_HOUR").orElseThrow();
        assertEquals(28.25, quote.subtotal(), 0.001);
        assertEquals(22.60, quote.afterPricing(), 0.001);
        assertEquals(2.26, quote.orderTypeCharge(), 0.001);
        assertEquals(24.86, quote.amountDue(), 0.001);
        assertEquals("SERVED", facade.findOrder(order.getId()).orElseThrow().getState().getName());
        Receipt receipt = facade.checkout(order.getId(), "DINE_IN", "HAPPY_HOUR").orElseThrow();
        assertEquals(quote.amountDue(), receipt.amountDue(), 0.001);
    }

    @Test
    public void quoteRefusesAnOrderThatIsNotServed() {
        Order order = facade.placeOrder(3, "", "", List.of(new OrderLine("B401", List.of())));
        assertThrows(IllegalStateException.class, () -> facade.quote(order.getId(), "TAKEOUT", "REGULAR"));
    }
}
