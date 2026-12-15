package com.group4bistro.domain.order;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Builder pattern: the builder.
 *
 * Assembles an Order step by step through a fluent API, then validates
 * everything in build(). An Order can therefore never exist without a valid
 * table number or at least one item, and callers never deal with the long
 * Order constructor.
 *
 * <pre>
 * Order order = new OrderBuilder()
 *         .forTable(5)
 *         .customer("Alex")
 *         .addItem(new ExtraCheese(new BaseOrderItem(burger)))
 *         .notes("No onions")
 *         .build();
 * </pre>
 */
public class OrderBuilder {

    private static final String ID_PREFIX = "ORD-";
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1001);

    private int tableNumber;
    private String customerName = "";
    private final List<OrderItem> items = new ArrayList<>();
    private String notes = "";

    public OrderBuilder forTable(int tableNumber) {
        this.tableNumber = tableNumber;
        return this;
    }

    public OrderBuilder customer(String customerName) {
        this.customerName = customerName;
        return this;
    }

    public OrderBuilder addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add an empty item to an order");
        }
        items.add(item);
        return this;
    }

    public OrderBuilder notes(String notes) {
        this.notes = notes;
        return this;
    }

    /**
     * Validates the collected parts and creates the Order with a fresh id
     * such as ORD-1001. An id is only used up when the build succeeds.
     */
    public Order build() {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be greater than 0, got " + tableNumber);
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        String id = ID_PREFIX + NEXT_ID.getAndIncrement();
        return new Order(id, tableNumber, customerName, items, notes);
    }

    /**
     * Continues numbering after the highest order number already in use, for
     * orders kept from an earlier run. Numbering only ever moves forward, so an
     * id is never handed out twice.
     */
    public static void continueNumberingAfter(int lastNumber) {
        NEXT_ID.accumulateAndGet(lastNumber + 1, Math::max);
    }

    /** The number in an order id such as ORD-1001, or empty for an id in another format. */
    public static OptionalInt numberOf(String orderId) {
        if (orderId == null || !orderId.startsWith(ID_PREFIX)) {
            return OptionalInt.empty();
        }
        try {
            return OptionalInt.of(Integer.parseInt(orderId.substring(ID_PREFIX.length())));
        } catch (NumberFormatException notANumber) {
            return OptionalInt.empty();
        }
    }
}
