package com.group4bistro.domain.order;

import java.util.List;

/**
 * The product built by the OrderBuilder (Builder pattern): a table's order,
 * its items (plain dishes or dishes wrapped in add-on decorators), and notes.
 * In Milestone 2 it also holds its current OrderState (State pattern), with
 * advance() and cancel() delegating to it.
 */
public class Order {

    private final String id;
    private final int tableNumber;
    private final String customerName;
    private final List<OrderItem> items;
    private final String notes;

    public Order(String id, int tableNumber, String customerName, List<OrderItem> items, String notes) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        this.id = id;
        this.tableNumber = tableNumber;
        this.customerName = customerName == null ? "" : customerName;
        this.items = List.copyOf(items);
        this.notes = notes == null ? "" : notes;
    }

    public String getId() {
        return id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getNotes() {
        return notes;
    }

    /** Sum of item prices (add-ons included), before any pricing strategy is applied. */
    public double getSubtotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getPrice();
        }
        return total;
    }
}
