package com.group4bistro.facade;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;

/**
 * Tests the kitchen through the facade, using real placed orders.
 */
public class RestaurantFacadeKitchenTests {

    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());

        @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    @Test
    public void aPlacedOrderCanBeSentToTheKitchenById() {
        Order order = facade.placeOrder(5, "Alex", "", List.of(
                new OrderLine("M203", List.of("EXTRA_CHEESE"))));

        assertTrue(facade.sendToKitchen(order.getId()));
        assertEquals(List.of(order.getId()), facade.getKitchenQueue().stream().map(Order::getId).toList());
        assertTrue(facade.getKitchenScreen().get(0).contains("Classic Cheeseburger + Extra Cheese"));
    }

    @Test
    public void sendingAnUnknownOrderIdReturnsFalse() {
        assertFalse(facade.sendToKitchen("ORD-0"));
        assertTrue(facade.getKitchenQueue().isEmpty());
    }

    @Test
    public void sendingTheSameOrderTwiceIsRejected() {
        Order order = facade.placeOrder(3, "Kim", "", List.of(new OrderLine("M204", null)));
        facade.sendToKitchen(order.getId());

        assertThrows(IllegalStateException.class, () -> facade.sendToKitchen(order.getId()));
    }

        @Test
    public void aCancelIsSavedAndUndoBringsBackTheSavedState() {
        Order order = facade.placeOrder(7, "Lee", "", List.of(new OrderLine("M201", List.of())));
        facade.sendToKitchen(order.getId());
        facade.advanceOrder(order.getId());

        facade.cancelOrder(order.getId());
        assertEquals("CANCELLED", facade.findOrder(order.getId()).orElseThrow().getState().getName());

        facade.undoLastCommand();
        assertEquals("PREPARING", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void theKitchenShowsEachOrdersCurrentStatus() {
        Order order = facade.placeOrder(8, "Ana", "", List.of(new OrderLine("S101", List.of())));
        facade.sendToKitchen(order.getId());
        facade.advanceOrder(order.getId());

        assertEquals("PREPARING", facade.getKitchenQueue().get(0).getState().getName());
        assertTrue(facade.getKitchenScreen().get(0).contains("PREPARING"));
    }

    @Test
    public void aServedOrderLeavesTheKitchenQueue() {
        Order order = facade.placeOrder(9, "Raj", "", List.of(new OrderLine("D302", List.of())));
        facade.sendToKitchen(order.getId());
        facade.advanceOrder(order.getId());
        facade.advanceOrder(order.getId());
        facade.advanceOrder(order.getId());

        assertTrue(facade.getKitchenQueue().isEmpty());
    }

    @Test
    public void theKitchenKnowsWhenEachOrderArrived() {
        java.time.Instant before = java.time.Instant.now();
        Order order = facade.placeOrder(9, "", "", List.of(new OrderLine("S101", List.of())));
        assertTrue(facade.getSentAt(order.getId()).isEmpty());
        facade.sendToKitchen(order.getId());
        java.time.Instant sent = facade.getSentAt(order.getId()).orElseThrow();
        assertFalse(sent.isBefore(before));
        facade.cancelOrder(order.getId());
        assertTrue(facade.getSentAt(order.getId()).isEmpty());
        facade.undoLastCommand();
        assertEquals(sent, facade.getSentAt(order.getId()).orElseThrow());
    }
}
