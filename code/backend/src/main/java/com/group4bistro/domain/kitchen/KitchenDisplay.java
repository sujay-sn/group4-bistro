package com.group4bistro.domain.kitchen;

import java.util.ArrayList;
import java.util.List;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;

/**
 * Observer pattern: a concrete observer.
 *
 * The screen above the stove. Whenever the kitchen announces an event, the
 * display redraws its ticket list from the kitchen, so it always shows the
 * orders being cooked in the right order, and logs what changed.
 */
public class KitchenDisplay implements OrderObserver {

    private final Kitchen kitchen;
    private final List<String> screen = new ArrayList<>();
    private final List<String> log = new ArrayList<>();

    public KitchenDisplay(Kitchen kitchen) {
        this.kitchen = kitchen;
    }

    @Override
    public void update(Order order, OrderEvent event) {
        String change = switch (event) {
            case SENT_TO_KITCHEN -> "new ticket " + order.getId();
            case CANCELLED -> "removed cancelled ticket " + order.getId();
            case SEND_UNDONE -> "removed ticket " + order.getId() + " (send undone)";
            case CANCEL_UNDONE -> "restored ticket " + order.getId() + " (cancel undone)";
            case STATUS_CHANGED -> "ticket " + order.getId() + " is now " + order.getState().getName();
            case PAID -> "order " + order.getId() + " was paid";
        };
        log.add("Kitchen display: " + change);
        redraw();
    }

    private void redraw() {
        screen.clear();
        for (Order ticket : kitchen.getActiveTickets()) {
            screen.add(ticket.getId() + " | Table " + ticket.getTableNumber() + " | "
                + ticket.getState().getName() + " | " + describeItems(ticket));
        }
    }

    private String describeItems(Order order) {
        List<String> names = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            names.add(item.getDescription());
        }
        return String.join(", ", names);
    }

    /** What the screen shows right now, one line per ticket. */
    public List<String> getScreen() {
        return List.copyOf(screen);
    }

    /** Every change the display has reacted to, oldest first. */
    public List<String> getLog() {
        return List.copyOf(log);
    }
}