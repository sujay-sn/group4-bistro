package com.group4bistro.demo;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.AddOnDecorator;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.order.OrderStates;
import com.group4bistro.facade.RestaurantFacade;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.OrderRepository;

/**
 * Runs every startup demo against storage that behaves like the database, so a
 * demo that would fail at startup fails here first. The Spring tests switch the
 * demos off, so without this test a broken demo is only found by starting the app.
 */
public class PatternDemoTests {

    @BeforeEach
    public void startWithAnEmptyKitchen() {
        Kitchen.getInstance().reset();
    }

    @Test
    public void everyDemoRunsAgainstDatabaseLikeStorage() {
        RestaurantFacade facade = new RestaurantFacade(new InMemoryMenuRepository(), new DatabaseLikeOrderRepository());
        List<PatternDemo> demos = List.of(new MenuPatternDemo(facade), new OrderPatternDemo(facade),
                new KitchenPatternDemo(facade), new PaymentPatternDemo(facade));

        PrintStream console = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(printed));
        try {
            for (PatternDemo demo : demos) {
                demo.run();
            }
        } finally {
            System.setOut(console);
        }

        assertTrue(printed.toString().contains("Singleton: there is one kitchen"));
    }

    /**
     * Stores orders the way the database does: only real order items (a
     * BaseOrderItem, possibly wrapped in add-on decorators) can be stored, and
     * every read returns a fresh copy.
     */
    private static class DatabaseLikeOrderRepository implements OrderRepository {

        private final Map<String, Order> rows = new LinkedHashMap<>();
        private int numbersHandedOut = 0;

        @Override
        public Order save(Order order) {
            for (OrderItem item : order.getItems()) {
                OrderItem inner = item;
                while (inner instanceof AddOnDecorator decorator) {
                    inner = decorator.getWrapped();
                }
                if (!(inner instanceof BaseOrderItem)) {
                    throw new IllegalArgumentException("Cannot store order item of type "
                            + inner.getClass().getSimpleName());
                }
            }
            rows.put(order.getId(), copy(order));
            return order;
        }

        @Override
        public Optional<Order> findById(String orderId) {
            return Optional.ofNullable(rows.get(orderId)).map(DatabaseLikeOrderRepository::copy);
        }

        @Override
        public List<Order> findAll() {
            return rows.values().stream().map(DatabaseLikeOrderRepository::copy).toList();
        }

        @Override
        public int findHighestOrderNumber() {
            return 0;
        }

        @Override
        public int nextOrderNumber() {
            return 1001 + rows.size() + numbersHandedOut++;
        }

        @Override
        public void saveSentAt(String orderId, Instant sentAt) {
        }

        @Override
        public Map<String, Instant> findSentTimes() {
            return Map.of();
        }

        private static Order copy(Order order) {
            Order copy = new Order(order.getId(), order.getTableNumber(), order.getCustomerName(),
                    order.getItems(), order.getNotes());
            copy.restoreState(OrderStates.fromName(order.getState().getName()));
            return copy;
        }
    }
}