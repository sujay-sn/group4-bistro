package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.persistence.MenuRepository;
import com.group4bistro.persistence.OrderRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Database-backed order storage. Orders are saved as rows and rebuilt with
 * their add-on decorators on every read, so each read returns a fresh Order
 * object: any change to an order must be saved again to be kept.
 *
 * Marked @Primary so Spring uses it instead of InMemoryOrderRepository, which
 * stays available for plain unit tests.
 */
@Repository
@Primary
public class JpaOrderRepository implements OrderRepository {

    private final OrderJpaRepository rows;
    private final MenuRepository menu;
    private final OrderEntityMapper mapper = new OrderEntityMapper();

    public JpaOrderRepository(OrderJpaRepository rows, MenuRepository menu) {
        this.rows = rows;
        this.menu = menu;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        OrderEntity row = rows.findById(order.getId())
                .orElseGet(() -> new OrderEntity(order.getId(), Instant.now()));
        row.update(order.getTableNumber(), order.getCustomerName(), order.getNotes(),
                order.getState().getName(), mapper.toLines(order));
        rows.save(row);
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(String orderId) {
        return rows.findById(orderId).map(row -> mapper.toDomain(row, menu));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return rows.findAllByOrderByPlacedAtAscIdAsc().stream()
                .map(row -> mapper.toDomain(row, menu))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public int findHighestOrderNumber() {
        return rows.findAllIds().stream()
                .mapToInt(id -> OrderBuilder.numberOf(id).orElse(0))
                .max()
                .orElse(0);
    }

    /**
     * Takes the number from a database sequence, so copies of the app sharing
     * the database never hand out the same one. Numbers that stored orders
     * already use (orders placed before the sequence existed) are skipped.
     */
    @Override
    @Transactional
    public int nextOrderNumber() {
        long number = rows.nextOrderNumber();
        while (rows.existsById(OrderBuilder.idFor(number))) {
            number = rows.nextOrderNumber();
        }
        return Math.toIntExact(number);
    }

    @Override
    @Transactional
    public void saveSentAt(String orderId, Instant sentAt) {
        rows.findById(orderId).ifPresent(row -> row.setSentAt(sentAt));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Instant> findSentTimes() {
        Map<String, Instant> times = new LinkedHashMap<>();
        for (OrderEntity row : rows.findBySentAtIsNotNullOrderBySentAtAscPlacedAtAscIdAsc()) {
            times.put(row.getId(), row.getSentAt());
        }
        return times;
    }
}
