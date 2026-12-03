package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: a concrete command.
 *
 * Wraps the request "stop cooking this order". Executing it removes the
 * order from the ticket list and remembers where it was, so undoing it puts
 * the order back in the same spot in the queue.
 *
 * In Milestone 2 this also calls order.cancel() (State pattern).
 */
public class CancelOrderCommand implements OrderCommand {

    private final Kitchen kitchen;
    private final Order order;
    private int previousPosition = -1;

    public CancelOrderCommand(Kitchen kitchen, Order order) {
        this.kitchen = kitchen;
        this.order = order;
    }

    @Override
    public void execute() {
        previousPosition = kitchen.removeTicket(order);
        kitchen.notifyObservers(order, OrderEvent.CANCELLED);
    }

    @Override
    public void undo() {
        if (previousPosition < 0) {
            throw new IllegalStateException("Cannot undo a cancel that never ran");
        }
        kitchen.addTicket(order, previousPosition);
        kitchen.notifyObservers(order, OrderEvent.CANCEL_UNDONE);
    }

    @Override
    public String describe() {
        return "Cancel order " + order.getId();
    }
}