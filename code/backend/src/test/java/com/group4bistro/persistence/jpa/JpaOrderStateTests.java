package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.ReadyState;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;
import com.group4bistro.persistence.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Runs against the real H2 database: the order's state must survive a save and reload.
 */
@SpringBootTest(properties = "bistro.demo.enabled=false")
public class JpaOrderStateTests {

    @Autowired
    private RestaurantFacade facade;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    public void statusIsStoredAndRebuiltAsTheRightStateClass() {
        Order placed = facade.placeOrder(6, "Noor", "", List.of(new OrderLine("D301", List.of())));
        facade.sendToKitchen(placed.getId());
        facade.advanceOrder(placed.getId());
        facade.advanceOrder(placed.getId());

        Order reloaded = orderRepository.findById(placed.getId()).orElseThrow();
        assertInstanceOf(ReadyState.class, reloaded.getState());
        assertEquals("READY", reloaded.getState().getName());
    }

    @Test
    public void aNewOrderIsStoredAsPlaced() {
        Order placed = facade.placeOrder(1, "", "", List.of(new OrderLine("B403", List.of())));
        assertEquals("PLACED", orderRepository.findById(placed.getId()).orElseThrow().getState().getName());
    }
}
