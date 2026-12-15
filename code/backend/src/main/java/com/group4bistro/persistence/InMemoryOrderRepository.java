package com.group4bistro.persistence;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import org.springframework.stereotype.Repository;

import java.time.Instant;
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
    private final Map<String, Instant> sentAt = new LinkedHashMap<>();
    private int lastNumber = 1000;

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

    @Override
    public synchronized int findHighestOrderNumber() {
        return orders.keySet().stream()
                .mapToInt(id -> OrderBuilder.numberOf(id).orElse(0))
                .max()
                .orElse(0);
    }

    @Override
    public synchronized int nextOrderNumber() {
        lastNumber = Math.max(lastNumber, findHighestOrderNumber()) + 1;
        return lastNumber;
    }

    @Override
    public synchronized void saveSentAt(String orderId, Instant time) {
        if (time == null) {
            sentAt.remove(orderId);
        } else if (orders.containsKey(orderId)) {
            sentAt.put(orderId, time);
        }
    }

    @Override
    public synchronized Map<String, Instant> findSentTimes() {
        return new LinkedHashMap<>(sentAt);
    }
}
