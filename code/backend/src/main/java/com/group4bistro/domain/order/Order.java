package com.group4bistro.domain.order;

import java.util.List;

/**
 * The product built by the OrderBuilder (Builder pattern): a table's order,
 * its items (plain dishes or dishes wrapped in add-on decorators), and notes.
 *
 * State pattern: the context. An order holds its current OrderState and hands
 * advance() and cancel() to it, so Order itself has no if-else on status: each
 * state class decides which move is allowed and which state comes next.
 */
public class Order {

    private final String id;
    private final int tableNumber;
    private final String customerName;
    private final List<OrderItem> items;
    private final String notes;
    private OrderState state = new PlacedState();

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

    /** The current state; every new order starts as PLACED. */
    public OrderState getState() {
        return state;
    }

    /** Moves to the next status; throws IllegalStateException if the current state forbids it. */
    public void advance() {
        state.advance(this);
    }

    /** Cancels the order; throws IllegalStateException if the current state forbids it. */
    public void cancel() {
        state.cancel(this);
    }

    /** Marks the order paid; the current state decides whether that is allowed. */
    public void pay() {
        state.pay(this);
    }

    /** Called by the state classes to switch to the state that comes next. */
    public void transitionTo(OrderState next) {
        if (next == null) {
            throw new IllegalArgumentException("Next state is required");
        }
        this.state = next;
    }

    /**
     * Puts back a state saved earlier, without the transition rules. Only for
     * undoing a kitchen cancel and for rebuilding an order loaded from storage;
     * normal moves go through advance() and cancel().
     */
    public void restoreState(OrderState saved) {
        if (saved == null) {
            throw new IllegalArgumentException("Saved state is required");
        }
        this.state = saved;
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
