package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: a concrete command.
 *
 * Wraps the request "start cooking this order". Executing it puts the order
 * on the kitchen's ticket list; undoing it takes the order back off.
 */
public class SendToKitchenCommand implements OrderCommand {

    private final Kitchen kitchen;
    private final Order order;

    public SendToKitchenCommand(Kitchen kitchen, Order order) {
        this.kitchen = kitchen;
        this.order = order;
    }

    @Override
    public void execute() {
        kitchen.addTicket(order);
        kitchen.notifyObservers(order, OrderEvent.SENT_TO_KITCHEN);
    }

    @Override
    public void undo() {
        kitchen.removeTicket(order);
        kitchen.notifyObservers(order, OrderEvent.SEND_UNDONE);
    }

    @Override
    public String describe() {
        return "Send order " + order.getId() + " to kitchen";
    }
}