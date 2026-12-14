package com.group4bistro.domain.kitchen;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;

/**
 * Tests for the kitchen: Command (queue, execute, undo) and Observer (attach, notify, detach).
 */
public class KitchenPatternTests {

    private final Kitchen kitchen = Kitchen.getInstance();
    private final Order orderA = order("ORD-1", 5, "Classic Cheeseburger");
    private final Order orderB = order("ORD-2", 3, "Grilled Salmon");
    private final Order orderC = order("ORD-3", 8, "Tomato Basil Soup");

        @BeforeEach
    public void startWithAnEmptyKitchen() {
        kitchen.reset();
    }

    @Test
    public void submittedCommandsWaitUntilRun() {
        kitchen.submit(new SendToKitchenCommand(kitchen, orderA));
        kitchen.submit(new SendToKitchenCommand(kitchen, orderB));
        assertEquals(2, kitchen.getPendingCommands().size());
        assertTrue(kitchen.getActiveTickets().isEmpty());

        kitchen.runPending();
        assertEquals(List.of("ORD-1", "ORD-2"), ticketIds());
        assertTrue(kitchen.getPendingCommands().isEmpty());
    }

    @Test
    public void undoReversesTheMostRecentCommandFirst() {
        sendAll(orderA, orderB, orderC);
        kitchen.execute(new CancelOrderCommand(kitchen, orderB));
        assertEquals(List.of("ORD-1", "ORD-3"), ticketIds());

        kitchen.undoLast();
        assertEquals(List.of("ORD-1", "ORD-2", "ORD-3"), ticketIds());

        kitchen.undoLast();
        assertEquals(List.of("ORD-1", "ORD-2"), ticketIds());
    }

    @Test
    public void undoWithNothingToUndoReturnsEmpty() {
        assertTrue(kitchen.undoLast().isEmpty());
    }

    @Test
    public void invalidCommandsAreRejectedAndNotRecorded() {
        sendAll(orderA);
        assertThrows(IllegalStateException.class,
                () -> kitchen.execute(new SendToKitchenCommand(kitchen, orderA)));
        assertThrows(IllegalStateException.class,
                () -> kitchen.execute(new CancelOrderCommand(kitchen, orderB)));
        assertEquals(1, kitchen.getHistory().size());
    }

        @Test
    public void cancelFindsTheOrderByIdEvenIfItIsADifferentCopy() {
        sendAll(orderA);
        Order sameIdDifferentObject = order("ORD-1", 5, "Classic Cheeseburger");
        kitchen.execute(new CancelOrderCommand(kitchen, sameIdDifferentObject));

        assertTrue(kitchen.getActiveTickets().isEmpty());
    }

    @Test
    public void everyAttachedObserverHearsEveryEvent() {
        KitchenDisplay display = new KitchenDisplay(kitchen);
        WaiterNotifier waiter = new WaiterNotifier();
        kitchen.attach(display);
        kitchen.attach(waiter);

        sendAll(orderA, orderB);
        kitchen.execute(new CancelOrderCommand(kitchen, orderA));
        kitchen.undoLast();

        assertEquals(4, display.getLog().size());
        assertEquals(4, waiter.getMessages().size());
        assertEquals("Waiter, table 5: order ORD-1 was cancelled", waiter.getMessages().get(2));
    }

    @Test
    public void displayShowsARestoredOrderInItsOldSpot() {
        KitchenDisplay display = new KitchenDisplay(kitchen);
        kitchen.attach(display);

        sendAll(orderA, orderB, orderC);
        kitchen.execute(new CancelOrderCommand(kitchen, orderB));
        kitchen.undoLast();

        assertEquals(3, display.getScreen().size());
        assertTrue(display.getScreen().get(1).startsWith("ORD-2"));
    }

    @Test
    public void detachedObserverHearsNothingMore() {
        WaiterNotifier waiter = new WaiterNotifier();
        kitchen.attach(waiter);
        sendAll(orderA);
        kitchen.detach(waiter);
        sendAll(orderB);

        assertEquals(1, waiter.getMessages().size());
    }

    @Test
    public void attachingTheSameObserverTwiceNotifiesItOnce() {
        WaiterNotifier waiter = new WaiterNotifier();
        kitchen.attach(waiter);
        kitchen.attach(waiter);
        sendAll(orderA);

        assertEquals(1, waiter.getMessages().size());
    }

    @Test
    public void observersHearAboutAPaidOrderThatHasLeftTheKitchen() {
        WaiterNotifier waiter = new WaiterNotifier();
        kitchen.attach(waiter);
        kitchen.orderPaid(orderA);
        kitchen.detach(waiter);

        assertEquals(List.of("Waiter, table 5: order ORD-1 is paid"), waiter.getMessages());
        assertTrue(kitchen.getActiveTickets().isEmpty());
    }

    private void sendAll(Order... orders) {
        for (Order order : orders) {
            kitchen.execute(new SendToKitchenCommand(kitchen, order));
        }
    }

    private List<String> ticketIds() {
        return kitchen.getActiveTickets().stream().map(Order::getId).toList();
    }

    private static Order order(String id, int table, String dish) {
        OrderItem item = new OrderItem() {
            @Override
            public String getDescription() {
                return dish;
            }

            @Override
            public double getPrice() {
                return 10.0;
            }
        };
        return new Order(id, table, "Guest", List.of(item), "");
    }
}