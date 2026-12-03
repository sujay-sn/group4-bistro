package com.group4bistro.facade;

import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RestaurantFacadeOrderTests {

    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());

    @Test
    public void placesTheContractExampleOrder() {
        Order order = facade.placeOrder(5, "Alex", "No onions", List.of(
                new OrderLine("M203", List.of("EXTRA_CHEESE", "MAKE_IT_COMBO")),
                new OrderLine("B401", List.of())));
        assertEquals("Classic Cheeseburger + Extra Cheese + Combo", order.getItems().get(0).getDescription());
        assertEquals(21.25, order.getItems().get(0).getPrice(), 0.001);
        assertEquals("Fresh Lemonade", order.getItems().get(1).getDescription());
        assertEquals(25.75, order.getSubtotal(), 0.001);
    }

    @Test
    public void placedOrdersCanBeFoundAgain() {
        Order order = facade.placeOrder(2, "Kim", "", List.of(new OrderLine("D301", null)));
        assertSame(order, facade.findOrder(order.getId()).orElseThrow());
        assertTrue(facade.findOrder("ORD-0").isEmpty());
    }

    @Test
    public void rejectsUnknownMenuItemsAndAddOns() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.placeOrder(1, "", "", List.of(new OrderLine("NOPE", List.of()))));
        assertThrows(IllegalArgumentException.class,
                () -> facade.placeOrder(1, "", "", List.of(new OrderLine("M203", List.of("GOLD_LEAF")))));
    }
}
