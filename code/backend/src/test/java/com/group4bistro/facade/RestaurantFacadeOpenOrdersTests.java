package com.group4bistro.facade;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RestaurantFacadeOpenOrdersTests {

    private RestaurantFacade facade;

    @BeforeEach
    public void freshKitchenAndStorage() {
        Kitchen.getInstance().reset();
        facade = new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());
    }

    private Order place(int table) {
        return facade.placeOrder(table, "", "", List.of(new OrderLine("B401", List.of())));
    }

    private List<String> openIds() {
        return facade.getOpenOrders().stream().map(Order::getId).toList();
    }

    @Test
    public void openOrdersListEveryOrderInProgressOldestFirst() {
        Order first = place(1);
        Order second = place(2);
        facade.sendToKitchen(second.getId());
        facade.advanceOrder(second.getId());

        assertEquals(List.of(first.getId(), second.getId()), openIds());
    }

    @Test
    public void paidOrdersLeaveTheOpenList() {
        Order paid = place(3);
        Order open = place(4);
        facade.sendToKitchen(paid.getId());
        for (int move = 0; move < 3; move++) {
            facade.advanceOrder(paid.getId());
        }
        facade.checkout(paid.getId(), "DINE_IN", "REGULAR");

        assertEquals(List.of(open.getId()), openIds());
    }

    @Test
    public void cancelledOrdersLeaveTheOpenList() {
        Order cancelled = place(5);
        facade.sendToKitchen(cancelled.getId());
        assertTrue(facade.cancelOrder(cancelled.getId()));

        assertTrue(openIds().isEmpty());
    }
}
