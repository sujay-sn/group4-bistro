package edu.neu.csye6300.domain.kitchen;

import edu.neu.csye6300.domain.order.Order;

/**
 * SHARED CONTRACT. Owner: Ganesh (Milestone 1).
 *
 * Observer pattern: anything that wants to hear about order changes
 * (kitchen display, waiter notifier, later the live browser feed over SSE).
 */
public interface OrderObserver {

    void update(Order order, OrderEvent event);
}