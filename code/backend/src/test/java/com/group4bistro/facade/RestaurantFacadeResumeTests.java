package com.group4bistro.facade;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import com.group4bistro.persistence.OrderRepository;

/**
 * A restart with storage that outlives it: the orders stay in the repository,
 * the kitchen (which lives in memory) starts empty, and a new facade resumes.
 */
public class RestaurantFacadeResumeTests {

    private final InMemoryMenuRepository menu = new InMemoryMenuRepository();
    private final OrderRepository orders = new InMemoryOrderRepository();
    private final RestaurantFacade beforeRestart = new RestaurantFacade(menu, orders);

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    private RestaurantFacade restart() {
        Kitchen.getInstance().reset();
        RestaurantFacade afterRestart = new RestaurantFacade(menu, orders);
        afterRestart.resumeFromStorage();
        return afterRestart;
    }

    private Order place(RestaurantFacade facade, int table) {
        return facade.placeOrder(table, "Guest", "", List.of(new OrderLine("M203", List.of())));
    }

    @Test
    public void ticketsStillInTheKitchenComeBackInOrderWithTheirTimes() {
        Order cooking = place(beforeRestart, 4);
        Order waiting = place(beforeRestart, 6);
        beforeRestart.sendToKitchen(cooking.getId());
        beforeRestart.sendToKitchen(waiting.getId());
        beforeRestart.advanceOrder(cooking.getId());
        Instant cookingSent = beforeRestart.getSentAt(cooking.getId()).orElseThrow();

        RestaurantFacade afterRestart = restart();

        assertEquals(List.of(cooking.getId(), waiting.getId()),
                afterRestart.getKitchenQueue().stream().map(Order::getId).toList());
        assertEquals("PREPARING", afterRestart.getKitchenQueue().get(0).getState().getName());
        assertEquals(cookingSent, afterRestart.getSentAt(cooking.getId()).orElseThrow());
    }

    @Test
    public void ordersThatLeftTheKitchenStayOut() {
        Order served = place(beforeRestart, 2);
        Order cancelled = place(beforeRestart, 3);
        Order neverSent = place(beforeRestart, 5);
        beforeRestart.sendToKitchen(served.getId());
        beforeRestart.advanceOrder(served.getId());
        beforeRestart.advanceOrder(served.getId());
        beforeRestart.advanceOrder(served.getId());
        beforeRestart.sendToKitchen(cancelled.getId());
        beforeRestart.cancelOrder(cancelled.getId());

        RestaurantFacade afterRestart = restart();

        assertTrue(afterRestart.getKitchenQueue().isEmpty());
        assertFalse(afterRestart.getSentAt(neverSent.getId()).isPresent());
    }

    @Test
    public void anUndoneCancelIsBackInTheKitchenAfterARestart() {
        Order order = place(beforeRestart, 7);
        beforeRestart.sendToKitchen(order.getId());
        beforeRestart.cancelOrder(order.getId());
        beforeRestart.undoLastCommand();

        RestaurantFacade afterRestart = restart();

        assertEquals(List.of(order.getId()), afterRestart.getKitchenQueue().stream().map(Order::getId).toList());
    }

    @Test
    public void twoCopiesOfTheAppSharingStorageNeverReuseANumber() {
        RestaurantFacade otherCopy = new RestaurantFacade(menu, orders);

        Order first = place(beforeRestart, 1);
        Order second = place(otherCopy, 2);
        Order third = place(beforeRestart, 3);

        assertEquals(3, List.of(first.getId(), second.getId(), third.getId()).stream().distinct().count());
        assertEquals(3, orders.findAll().size());
        assertEquals(1, orders.findById(first.getId()).orElseThrow().getTableNumber());
    }

    @Test
    public void newOrdersContinueNumberingAfterTheStoredOnes() {
        Order last = place(beforeRestart, 1);
        int lastNumber = OrderBuilder.numberOf(last.getId()).orElseThrow();

        assertEquals(lastNumber, orders.findHighestOrderNumber());

        RestaurantFacade afterRestart = restart();
        Order next = place(afterRestart, 1);

        assertTrue(OrderBuilder.numberOf(next.getId()).orElseThrow() > lastNumber);
    }
}
