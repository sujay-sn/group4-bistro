package com.group4bistro.domain.order;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;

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
    private IntSupplier numbers = NEXT_ID::getAndIncrement;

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
     * Takes the order number from the given source instead of the builder's
     * own counter, which only knows the orders built in this run of the app.
     * Storage shared by several running copies of the app hands out numbers
     * this way, so no two of them build orders with the same id.
     */
    public OrderBuilder numberedBy(IntSupplier numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("An order needs a source of order numbers");
        }
        this.numbers = numbers;
        return this;
    }

    /**
     * Validates the collected parts and creates the Order with a fresh id
     * such as ORD-1001. A number is only taken once the parts are valid.
     */
    public Order build() {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be greater than 0, got " + tableNumber);
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        return new Order(idFor(numbers.getAsInt()), tableNumber, customerName, items, notes);
    }

    /** The order id for a number: 1001 gives ORD-1001. */
    public static String idFor(long number) {
        return ID_PREFIX + number;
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
