package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderState;

/**
 * Command pattern: a concrete command.
 *
 * Wraps the request "stop cooking this order". Executing it asks the order to
 * cancel itself (State pattern: the order's current state decides whether a
 * cancel is allowed), then removes it from the ticket list. It remembers the
 * order's earlier state and its place in the queue, so undoing it restores
 * both.
 */
public class CancelOrderCommand implements OrderCommand {

    private final Kitchen kitchen;
    private final Order order;
    private OrderState previousState;
    private int previousPosition = -1;

    public CancelOrderCommand(Kitchen kitchen, Order order) {
        this.kitchen = kitchen;
        this.order = order;
    }

    @Override
    public void execute() {
        if (!kitchen.hasTicket(order.getId())) {
            throw new IllegalStateException("Order " + order.getId() + " is not in the kitchen");
        }
        previousState = order.getState();
        order.cancel();
        previousPosition = kitchen.removeTicket(order);
        kitchen.notifyObservers(order, OrderEvent.CANCELLED);
    }

    @Override
    public void undo() {
        if (previousPosition < 0) {
            throw new IllegalStateException("Cannot undo a cancel that never ran");
        }
        order.restoreState(previousState);
        kitchen.addTicket(order, previousPosition);
        kitchen.notifyObservers(order, OrderEvent.CANCEL_UNDONE);
    }

    @Override
    public Order getOrder() {
        return order;
    }

    @Override
    public String describe() {
        return "Cancel order " + order.getId();
    }
}