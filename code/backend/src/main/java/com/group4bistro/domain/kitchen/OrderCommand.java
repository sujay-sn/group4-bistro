package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: a request to the kitchen wrapped as an object, so it can
 * be queued, executed later, and undone.
 */
public interface OrderCommand {

    void execute();

    void undo();

    /** Short description for logs and the demo, e.g. "Send order ORD-1 to kitchen". */
    String describe();

     /** The order this command acts on, so the caller can save it after execute() or undo(). */
    Order getOrder();
}