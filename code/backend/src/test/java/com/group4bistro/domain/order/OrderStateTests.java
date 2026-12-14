package com.group4bistro.domain.order;

import com.group4bistro.domain.menu.BeverageFactory;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderStateTests {

    private final OrderItem lemonade = new BaseOrderItem(
            new BeverageFactory().createItem("B401", "Fresh Lemonade", "", 4.50, true));

    private Order newOrder() {
        return new OrderBuilder().forTable(4).addItem(lemonade).build();
    }

    private Order orderAdvancedTimes(int moves) {
        Order order = newOrder();
        for (int move = 0; move < moves; move++) {
            order.advance();
        }
        return order;
    }

    private Order paidOrder() {
        Order order = orderAdvancedTimes(3);
        order.pay();
        return order;
    }

    @Test
    public void newOrderStartsPlaced() {
        assertInstanceOf(PlacedState.class, newOrder().getState());
        assertEquals("PLACED", newOrder().getState().getName());
    }

    @Test
    public void advanceWalksTheWholeLifecycle() {
        Order order = newOrder();
        for (String expected : List.of("PREPARING", "READY", "SERVED")) {
            order.advance();
            assertEquals(expected, order.getState().getName());
        }
        order.pay();
        assertEquals("PAID", order.getState().getName());
    }

    @Test
    public void servedOrderCannotAdvanceToPaid() {
        Order order = orderAdvancedTimes(3);
        IllegalStateException e = assertThrows(IllegalStateException.class, order::advance);
        assertEquals("A SERVED order becomes PAID only through checkout", e.getMessage());
        assertInstanceOf(ServedState.class, order.getState());
    }

    @Test
    public void payIsRefusedUntilTheOrderIsServed() {
        for (int moves = 0; moves <= 2; moves++) {
            Order order = orderAdvancedTimes(moves);
            String before = order.getState().getName();
            assertThrows(IllegalStateException.class, order::pay);
            assertEquals(before, order.getState().getName());
        }
        Order cancelled = newOrder();
        cancelled.cancel();
        assertThrows(IllegalStateException.class, cancelled::pay);
        assertInstanceOf(CancelledState.class, cancelled.getState());
    }

    @Test
    public void cancelIsAllowedUntilTheOrderIsServed() {
        for (int moves = 0; moves <= 2; moves++) {
            Order order = orderAdvancedTimes(moves);
            order.cancel();
            assertInstanceOf(CancelledState.class, order.getState());
        }
    }

    @Test
    public void cancelIsRefusedOnceServedOrPaid() {
        for (Order order : List.of(orderAdvancedTimes(3), paidOrder())) {
            String before = order.getState().getName();
            assertThrows(IllegalStateException.class, order::cancel);
            assertEquals(before, order.getState().getName());
        }
    }

    @Test
    public void paidOrderCannotAdvanceOrBePaidAgain() {
        Order order = paidOrder();
        IllegalStateException e = assertThrows(IllegalStateException.class, order::advance);
        assertEquals("Cannot advance an order that is already PAID", e.getMessage());
        assertThrows(IllegalStateException.class, order::pay);
        assertInstanceOf(PaidState.class, order.getState());
    }

    @Test
    public void cancelledOrderCannotAdvanceOrCancelAgain() {
        Order order = newOrder();
        order.cancel();
        assertThrows(IllegalStateException.class, order::advance);
        assertThrows(IllegalStateException.class, order::cancel);
        assertInstanceOf(CancelledState.class, order.getState());
    }

    @Test
    public void restoreStatePutsBackASavedState() {
        Order order = orderAdvancedTimes(1);
        OrderState saved = order.getState();
        order.cancel();
        order.restoreState(saved);
        assertInstanceOf(PreparingState.class, order.getState());
        order.advance();
        assertEquals("READY", order.getState().getName());
    }

    @Test
    public void restoreStateRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> newOrder().restoreState(null));
    }

    @Test
    public void everyStatusNameMapsBackToItsState() {
        for (String name : List.of("PLACED", "PREPARING", "READY", "SERVED", "PAID", "CANCELLED")) {
            assertEquals(name, OrderStates.fromName(name).getName());
        }
        assertThrows(IllegalArgumentException.class, () -> OrderStates.fromName("COOKING"));
    }

    @Test
    public void eachStateNamesItsNextMoveAndWhoMayMakeIt() {
        assertEquals(Optional.of("start cooking"), new PlacedState().getNextStep());
        assertEquals(Set.of(StaffRole.CHEF, StaffRole.MANAGER), new PlacedState().getAdvanceRoles());
        assertEquals(Optional.of("mark ready"), new PreparingState().getNextStep());
        assertEquals(Set.of(StaffRole.CHEF, StaffRole.MANAGER), new PreparingState().getAdvanceRoles());
        assertEquals(Optional.of("mark served"), new ReadyState().getNextStep());
        assertEquals(Set.of(StaffRole.WAITER, StaffRole.MANAGER), new ReadyState().getAdvanceRoles());
        for (OrderState finished : List.of(new ServedState(), new PaidState(), new CancelledState())) {
            assertEquals(Optional.empty(), finished.getNextStep());
            assertEquals(Set.of(), finished.getAdvanceRoles());
        }
    }
}
