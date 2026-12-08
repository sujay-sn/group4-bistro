package com.group4bistro.domain.kitchen;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;

/**
 * Tests for the kitchen working with the order's State: cancel asks the order,
 * undo restores the earlier state, and status changes reach the kitchen.
 */
public class KitchenOrderStateTests {

    private final Kitchen kitchen = Kitchen.getInstance();
    private final Order order = order("ORD-S1", 4);

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        kitchen.reset();
    }

    @Test
    public void cancellingMarksTheOrderCancelled() {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        kitchen.execute(new CancelOrderCommand(kitchen, order));

        assertEquals("CANCELLED", order.getState().getName());
        assertFalse(kitchen.hasTicket(order.getId()));
    }

    @Test
    public void undoingACancelRestoresTheEarlierState() {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        order.advance();
        kitchen.execute(new CancelOrderCommand(kitchen, order));

        kitchen.undoLast();

        assertEquals("PREPARING", order.getState().getName());
        assertTrue(kitchen.hasTicket(order.getId()));
    }

    @Test
    public void theOrdersStateCanRefuseACancel() {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        order.advance();
        order.advance();
        order.advance();

        assertThrows(IllegalStateException.class, () -> kitchen.execute(new CancelOrderCommand(kitchen, order)));
        assertEquals("SERVED", order.getState().getName());
        assertEquals(1, kitchen.getHistory().size());
    }

    @Test
    public void onlyAPlacedOrderCanBeSent() {
        order.cancel();

        assertThrows(IllegalStateException.class, () -> kitchen.execute(new SendToKitchenCommand(kitchen, order)));
        assertTrue(kitchen.getActiveTickets().isEmpty());
    }

    @Test
    public void aSendCannotBeUndoneOnceTheKitchenAcceptedTheOrder() {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        order.advance();
        kitchen.orderStatusChanged(order);

        assertThrows(IllegalStateException.class, () -> kitchen.undoLast());
        assertTrue(kitchen.hasTicket(order.getId()));
    }

    @Test
    public void statusChangesReachTheObservers() {
        WaiterNotifier waiter = new WaiterNotifier();
        kitchen.attach(waiter);
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        order.advance();
        kitchen.orderStatusChanged(order);
        kitchen.detach(waiter);

        assertEquals("Waiter, table 4: order ORD-S1 is now PREPARING", waiter.getMessages().get(1));
    }

    @Test
    public void aServedOrderLeavesTheKitchen() {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
        order.advance();
        order.advance();
        order.advance();
        kitchen.orderStatusChanged(order);

        assertFalse(kitchen.hasTicket(order.getId()));
    }

    private static Order order(String id, int table) {
        OrderItem item = new OrderItem() {
            @Override
            public String getDescription() {
                return "Grilled Salmon";
            }

            @Override
            public double getPrice() {
                return 22.0;
            }
        };
        return new Order(id, table, "Guest", List.of(item), "");
    }
}