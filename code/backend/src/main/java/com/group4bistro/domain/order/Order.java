package com.group4bistro.domain.order;

import java.util.List;

/**
 * SHARED CONTRACT. Owner: Sakshi (Milestone 1).
 *
 * The product built by the OrderBuilder (Builder pattern). Kept minimal so
 * Ganesh (kitchen) and Thejashvi (pricing and payment) can code against it
 * from day one. Sakshi can extend it; keep the existing getters stable, since
 * other packages depend on them. In Milestone 2, Sakshi adds the current OrderState here
 * (State pattern), with advance() and cancel() delegating to it.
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
