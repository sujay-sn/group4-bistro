package com.group4bistro.persistence;

import com.group4bistro.domain.order.Order;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Storage for orders, behind an interface so the facade never knows where
 * orders live. Milestone 1 uses InMemoryOrderRepository; Milestone 2 adds a
 * database-backed version without touching the facade.
 */
public interface OrderRepository {

    /** Stores the order (replacing any order with the same id) and returns it. */
    Order save(Order order);

    Optional<Order> findById(String orderId);

    /** Every stored order, oldest first. */
    List<Order> findAll();

    /** The highest number among stored order ids (ORD-1004 gives 1004); 0 when there are none. */
    int findHighestOrderNumber();

    /**
     * Hands out the number for a new order: from 1001, after every stored
     * order's number, and never the same number twice, even to several running
     * copies of the app that share the storage.
     */
    int nextOrderNumber();

    /** Records when the order reached the kitchen, or null once it is no longer there. */
    void saveSentAt(String orderId, Instant sentAt);

    /** When each stored order now in the kitchen was sent there, by order id, earliest sent first. */
    Map<String, Instant> findSentTimes();
}
