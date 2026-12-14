package com.group4bistro.facade;

import com.group4bistro.domain.auth.StaffRole;
import com.group4bistro.domain.checkout.Receipt;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.payment.StripeCardPayments;
import com.group4bistro.domain.payment.StripeIntent;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RestaurantFacadeCardCheckoutTests {

    private final List<Long> chargedCents = new ArrayList<>();
    private StripeIntent stripeAnswer = new StripeIntent("pi_test_1", "succeeded", null, null);

    /** Card payments in front of a stand-in for Stripe, so these tests need no network or keys. */
    private final RestaurantFacade facade = new RestaurantFacade(new InMemoryMenuRepository(),
            new InMemoryOrderRepository(), () -> Optional.of(StaffRole.MANAGER),
            new StripeCardPayments((amountInCents, currency, card, orderId, idempotencyKey) -> {
                chargedCents.add(amountInCents);
                return stripeAnswer;
            }));

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    /** Cheeseburger, lemonade and lava cake ($28.25), sent to the kitchen and moved on to SERVED. */
    private Order servedOrder(RestaurantFacade restaurant) {
        Order order = restaurant.placeOrder(7, "Priya", "", List.of(
                new OrderLine("M203", List.of()), new OrderLine("B401", List.of()), new OrderLine("D301", List.of())));
        restaurant.sendToKitchen(order.getId());
        restaurant.advanceOrder(order.getId());
        restaurant.advanceOrder(order.getId());
        restaurant.advanceOrder(order.getId());
        return order;
    }

    @Test
    public void approvedCardPaymentMarksTheOrderPaid() {
        Order order = servedOrder(facade);
        Receipt receipt = facade.checkout(order.getId(), "DINE_IN", "HAPPY_HOUR", "CARD", "pm_card_visa")
                .orElseThrow();
        assertTrue(receipt.payment().success());
        assertEquals("pi_test_1", receipt.payment().transactionId());
        assertEquals(List.of(2486L), chargedCents);
        assertEquals("PAID", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void approvedPaymentIsAnnouncedToKitchenObservers() {
        Order order = servedOrder(facade);
        facade.checkout(order.getId(), "DINE_IN", "REGULAR", "CARD", "pm_card_visa").orElseThrow();
        List<String> messages = facade.getWaiterMessages();
        assertEquals("Waiter, table 7: order " + order.getId() + " is paid", messages.get(messages.size() - 1));
    }

    @Test
    public void declinedPaymentIsNotAnnounced() {
        stripeAnswer = new StripeIntent(null, null, "card_error", "Your card was declined.");
        Order order = servedOrder(facade);
        int before = facade.getWaiterMessages().size();
        facade.checkout(order.getId(), "DINE_IN", "REGULAR", "CARD", "pm_card_chargeDeclined").orElseThrow();
        assertEquals(before, facade.getWaiterMessages().size());
    }

    @Test
    public void declinedCardLeavesTheOrderServed() {
        stripeAnswer = new StripeIntent(null, null, "card_error", "Your card was declined.");
        Order order = servedOrder(facade);
        Receipt receipt = facade.checkout(order.getId(), "TAKEOUT", "REGULAR", "CARD", "pm_card_chargeDeclined")
                .orElseThrow();
        assertFalse(receipt.payment().success());
        assertEquals("SERVED", facade.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void orderThatIsNotServedIsRefusedBeforeTheCardIsCharged() {
        Order order = facade.placeOrder(3, "Riley", "", List.of(new OrderLine("B401", List.of())));
        assertThrows(IllegalStateException.class,
                () -> facade.checkout(order.getId(), "DINE_IN", "REGULAR", "CARD", "pm_card_visa"));
        assertTrue(chargedCents.isEmpty());
    }

    @Test
    public void cardPaymentNeedsACard() {
        Order order = servedOrder(facade);
        assertThrows(IllegalArgumentException.class,
                () -> facade.checkout(order.getId(), "DINE_IN", "REGULAR", "CARD", " "));
        assertTrue(chargedCents.isEmpty());
    }

    @Test
    public void cardPaymentIsRefusedWhenCardsAreNotSetUp() {
        RestaurantFacade withoutCards = new RestaurantFacade(new InMemoryMenuRepository(),
                new InMemoryOrderRepository(), () -> Optional.of(StaffRole.MANAGER));
        Order order = servedOrder(withoutCards);
        assertFalse(withoutCards.isCardPaymentEnabled());
        assertThrows(IllegalArgumentException.class,
                () -> withoutCards.checkout(order.getId(), "DINE_IN", "REGULAR", "CARD", "pm_card_visa"));
        assertEquals("SERVED", withoutCards.findOrder(order.getId()).orElseThrow().getState().getName());
    }

    @Test
    public void posIsStillTheDefaultPaymentMethod() {
        Order order = servedOrder(facade);
        Receipt receipt = facade.checkout(order.getId(), "DINE_IN", "REGULAR", null, null).orElseThrow();
        assertTrue(receipt.payment().transactionId().startsWith("POS-"));
        assertTrue(chargedCents.isEmpty());
    }

    @Test
    public void unknownPaymentMethodIsRejected() {
        Order order = servedOrder(facade);
        assertThrows(IllegalArgumentException.class,
                () -> facade.checkout(order.getId(), "DINE_IN", "REGULAR", "CASH", null));
    }
}
