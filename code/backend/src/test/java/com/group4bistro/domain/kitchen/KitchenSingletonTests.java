package com.group4bistro.domain.kitchen;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.order.Order;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;

/**
 * Tests for the Singleton: one Kitchen, reachable only through getInstance().
 */
public class KitchenSingletonTests {

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    @Test
    public void getInstanceAlwaysReturnsTheSameKitchen() {
        assertSame(Kitchen.getInstance(), Kitchen.getInstance());
    }

    @Test
    public void noOtherCodeCanCreateAKitchen() {
        for (Constructor<?> constructor : Kitchen.class.getDeclaredConstructors()) {
            assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        }
    }

    @Test
    public void twoFacadesShareTheOneKitchen() {
        RestaurantFacade first = new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());
        RestaurantFacade second = new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());
        Order order = first.placeOrder(4, "Sam", "", List.of(new OrderLine("M204", List.of())));
        first.sendToKitchen(order.getId());

        assertEquals(List.of(order.getId()), second.getKitchenQueue().stream().map(Order::getId).toList());
    }

    @Test
    public void resetEmptiesTheKitchen() {
        RestaurantFacade facade = new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());
        Order order = facade.placeOrder(2, "Kim", "", List.of(new OrderLine("D301", List.of())));
        facade.sendToKitchen(order.getId());

        Kitchen.getInstance().reset();

        assertTrue(Kitchen.getInstance().getActiveTickets().isEmpty());
        assertTrue(Kitchen.getInstance().getHistory().isEmpty());
    }
}