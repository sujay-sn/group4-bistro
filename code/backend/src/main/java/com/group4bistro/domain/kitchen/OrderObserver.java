package com.group4bistro.domain.kitchen;

import com.group4bistro.domain.order.Order;

/**
 * SHARED CONTRACT. Owner: Ganesh (Milestone 1).
 *
 * Observer pattern: anything that wants to hear about order changes
 * (kitchen display, waiter notifier, later the live browser feed over SSE).
 */
public interface OrderObserver {

    void update(Order order, OrderEvent event);
}