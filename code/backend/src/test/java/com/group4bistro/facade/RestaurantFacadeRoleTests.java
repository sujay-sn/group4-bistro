package com.group4bistro.facade;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.auth.CurrentStaff;
import com.group4bistro.domain.auth.NotAuthorizedException;
import com.group4bistro.domain.auth.StaffRole;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;

public class RestaurantFacadeRoleTests {

    private final AtomicReference<StaffRole> signedIn = new AtomicReference<>(StaffRole.WAITER);
    private final CurrentStaff currentStaff = () -> Optional.ofNullable(signedIn.get());
    private final RestaurantFacade facade =
            new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository(), currentStaff);

    private Order placeAndSend() {
        Order order = facade.placeOrder(5, "Alex", "", List.of(new OrderLine("M203", List.of())));
        facade.sendToKitchen(order.getId());
        return order;
    }

    private List<String> queueIds() {
        return facade.getKitchenQueue().stream().map(Order::getId).toList();
    }

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    @Test
    public void waiterMaySendButNotCancel() {
        Order order = placeAndSend();
        assertThrows(NotAuthorizedException.class, () -> facade.cancelOrder(order.getId()));
        assertEquals(List.of(order.getId()), queueIds());
    }

    @Test
    public void chefMayCancelButNotSend() {
        Order order = placeAndSend();
        signedIn.set(StaffRole.CHEF);
        assertTrue(facade.cancelOrder(order.getId()));
        assertTrue(queueIds().isEmpty());
        Order another = facade.placeOrder(6, "Kim", "", List.of(new OrderLine("B401", List.of())));
        assertThrows(NotAuthorizedException.class, () -> facade.sendToKitchen(another.getId()));
    }

    @Test
    public void refusedUndoLeavesTheHistoryForSomeoneAllowed() {
        Order order = placeAndSend();
        signedIn.set(StaffRole.CHEF);
        facade.cancelOrder(order.getId());
        signedIn.set(StaffRole.WAITER);
        assertThrows(NotAuthorizedException.class, () -> facade.undoLastCommand());
        assertTrue(queueIds().isEmpty());
        signedIn.set(StaffRole.CHEF);
        assertEquals(Optional.of("Cancel order " + order.getId()), facade.undoLastCommand());
        assertEquals(List.of(order.getId()), queueIds());
    }

    @Test
    public void managerMayDoEverything() {
        signedIn.set(StaffRole.MANAGER);
        Order order = placeAndSend();
        assertTrue(facade.cancelOrder(order.getId()));
        assertTrue(facade.undoLastCommand().isPresent());
    }

    @Test
    public void nobodySignedInMayNotRunKitchenCommands() {
        signedIn.set(null);
        Order order = facade.placeOrder(2, "Lee", "", List.of(new OrderLine("D301", List.of())));
        assertThrows(NotAuthorizedException.class, () -> facade.sendToKitchen(order.getId()));
    }

    private String statusOf(Order order) {
        return facade.findOrder(order.getId()).orElseThrow().getState().getName();
    }

    @Test
    public void waiterMayNotStartCookingOrMarkReady() {
        Order order = placeAndSend();
        NotAuthorizedException refused =
                assertThrows(NotAuthorizedException.class, () -> facade.advanceOrder(order.getId()));
        assertEquals("Only CHEF or MANAGER may start cooking order " + order.getId()
                + "; you are signed in as WAITER", refused.getMessage());
        assertEquals("PLACED", statusOf(order));
    }

    @Test
    public void chefCooksAndWaiterServes() {
        Order order = placeAndSend();
        signedIn.set(StaffRole.CHEF);
        facade.advanceOrder(order.getId());
        facade.advanceOrder(order.getId());
        assertEquals("READY", statusOf(order));
        assertThrows(NotAuthorizedException.class, () -> facade.advanceOrder(order.getId()));
        assertEquals("READY", statusOf(order));
        signedIn.set(StaffRole.WAITER);
        facade.advanceOrder(order.getId());
        assertEquals("SERVED", statusOf(order));
    }

    @Test
    public void managerMayMakeEveryMove() {
        signedIn.set(StaffRole.MANAGER);
        Order order = placeAndSend();
        for (int move = 0; move < 3; move++) {
            facade.advanceOrder(order.getId());
        }
        assertEquals("SERVED", statusOf(order));
    }

    @Test
    public void servedOrderIsRefusedByItsStateNotByRole() {
        signedIn.set(StaffRole.MANAGER);
        Order order = placeAndSend();
        for (int move = 0; move < 3; move++) {
            facade.advanceOrder(order.getId());
        }
        signedIn.set(StaffRole.CHEF);
        IllegalStateException refused =
                assertThrows(IllegalStateException.class, () -> facade.advanceOrder(order.getId()));
        assertEquals("A SERVED order becomes PAID only through checkout", refused.getMessage());
    }

    @Test
    public void nobodySignedInMayNotAdvanceOrders() {
        Order order = placeAndSend();
        signedIn.set(null);
        NotAuthorizedException refused =
                assertThrows(NotAuthorizedException.class, () -> facade.advanceOrder(order.getId()));
        assertFalse(refused.getMessage().contains("signed in as"));
    }
}
