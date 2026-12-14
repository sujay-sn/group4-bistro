package com.group4bistro.domain.kitchen;

import java.util.ArrayList;
import java.util.List;

import com.group4bistro.domain.order.Order;

/**
 * Observer pattern: a concrete observer.
 *
 * The waiter's buzzer. Turns each kitchen event into a short message for the
 * table the order belongs to.
 */
public class WaiterNotifier implements OrderObserver {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void update(Order order, OrderEvent event) {
        String text = switch (event) {
            case SENT_TO_KITCHEN -> "order " + order.getId() + " is now being prepared";
            case CANCELLED -> "order " + order.getId() + " was cancelled";
            case SEND_UNDONE -> "order " + order.getId() + " was pulled back from the kitchen";
            case CANCEL_UNDONE -> "cancel of order " + order.getId()
                + " was reversed, it is cooking again";
            case STATUS_CHANGED -> "order " + order.getId() + " is now " + order.getState().getName();
            case PAID -> "order " + order.getId() + " is paid";
        };
        messages.add("Waiter, table " + order.getTableNumber() + ": " + text);
    }

    /** Every message sent to the waiter, oldest first. */
    public List<String> getMessages() {
        return List.copyOf(messages);
    }
}