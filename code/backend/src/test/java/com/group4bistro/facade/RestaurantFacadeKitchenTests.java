package com.group4bistro.facade;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;

/**
 * Tests the kitchen through the facade, using real placed orders.
 */
public class RestaurantFacadeKitchenTests {

    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());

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
        assertTrue(!facade.sendToKitchen("ORD-0"));
        assertTrue(facade.getKitchenQueue().isEmpty());
    }

    @Test
    public void sendingTheSameOrderTwiceIsRejected() {
        Order order = facade.placeOrder(3, "Kim", "", List.of(new OrderLine("M204", null)));
        facade.sendToKitchen(order.getId());

        assertThrows(IllegalStateException.class, () -> facade.sendToKitchen(order.getId()));
    }
}