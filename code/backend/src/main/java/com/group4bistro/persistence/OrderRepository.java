package com.group4bistro.persistence;

import com.group4bistro.domain.order.Order;

import java.util.List;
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
}
