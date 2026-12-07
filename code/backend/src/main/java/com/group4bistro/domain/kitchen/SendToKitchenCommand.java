package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: a concrete command.
 *
 * Wraps the request "start cooking this order". Executing it puts the order
 * on the kitchen's ticket list; undoing it takes the order back off. Only a
 * PLACED order can be sent, and a send can only be undone while the kitchen
 * has not accepted the order yet.
 */
public class SendToKitchenCommand implements OrderCommand {

    private static final String PLACED = "PLACED";

    private final Kitchen kitchen;
    private final Order order;

    public SendToKitchenCommand(Kitchen kitchen, Order order) {
        this.kitchen = kitchen;
        this.order = order;
    }

    @Override
    public void execute() {
        if (!PLACED.equals(order.getState().getName())) {
            throw new IllegalStateException("Only a PLACED order can be sent to the kitchen; "
                    + order.getId() + " is " + order.getState().getName());
        }
        kitchen.addTicket(order);
        kitchen.notifyObservers(order, OrderEvent.SENT_TO_KITCHEN);
    }

    @Override
    public void undo() {
        Order ticket = kitchen.findTicket(order.getId()).orElseThrow(() ->
                new IllegalStateException("Order " + order.getId() + " is no longer in the kitchen"));
        if (!PLACED.equals(ticket.getState().getName())) {
            throw new IllegalStateException("Too late to undo: the kitchen already accepted order " + order.getId());
        }
        kitchen.removeTicket(order);
        kitchen.notifyObservers(order, OrderEvent.SEND_UNDONE);
    }

    @Override
    public Order getOrder() {
        return order;
    }

    @Override
    public String describe() {
        return "Send order " + order.getId() + " to kitchen";
    }
}