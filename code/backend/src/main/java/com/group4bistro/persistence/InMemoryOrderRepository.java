package com.group4bistro.persistence;

import com.group4bistro.domain.order.Order;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Milestone 1 storage: orders are kept in memory, in the order they were placed.
 */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    @Override
    public synchronized Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public synchronized Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public synchronized List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }
}
