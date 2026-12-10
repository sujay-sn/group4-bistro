package com.group4bistro.facade;

import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RestaurantFacadeOrderStateTests {

    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());

    private Order placeLemonade() {
        return facade.placeOrder(3, "Riley", "", List.of(new OrderLine("B401", List.of())));
    }

    @Test
    public void kitchenMustHaveTheOrderBeforeItCanBeAccepted() {
        Order order = placeLemonade();
        assertThrows(IllegalStateException.class, () -> facade.advanceOrder(order.getId()));
        assertEquals("PLACED", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void advanceMovesASentOrderThroughItsStatuses() {
        Order order = placeLemonade();
        facade.sendToKitchen(order.getId());
        for (String expected : List.of("PREPARING", "READY", "SERVED")) {
            assertEquals(expected, facade.advanceOrder(order.getId()).orElseThrow().getState().getName());
        }
        assertThrows(IllegalStateException.class, () -> facade.advanceOrder(order.getId()));
        assertEquals("SERVED", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void advancingAnUnknownOrderFindsNothing() {
        assertTrue(facade.advanceOrder("ORD-0").isEmpty());
    }
}
