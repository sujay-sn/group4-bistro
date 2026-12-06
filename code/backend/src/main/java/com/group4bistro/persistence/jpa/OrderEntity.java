package com.group4bistro.persistence.jpa;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Database row for a placed order. The lines are stored as menu item ids plus
 * add-on codes; OrderEntityMapper rebuilds the decorated order items from them.
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private String id;

    private int tableNumber;

    private String customerName;

    @Column(length = 500)
    private String notes;

    /** When the order was first stored; keeps findAll() in placing order. */
    @Column(nullable = false)
    private Instant placedAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id", nullable = false)
    @OrderColumn(name = "line_number")
    private List<OrderLineEntity> lines = new ArrayList<>();

    public OrderEntity() {
    }

    public OrderEntity(String id, Instant placedAt) {
        this.id = id;
        this.placedAt = placedAt;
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

    public String getNotes() {
        return notes;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public List<OrderLineEntity> getLines() {
        return lines;
    }

    /** Copies the order details in; lines are replaced, not appended. */
    public void update(int tableNumber, String customerName, String notes, List<OrderLineEntity> newLines) {
        this.tableNumber = tableNumber;
        this.customerName = customerName;
        this.notes = notes;
        this.lines.clear();
        this.lines.addAll(newLines);
    }
}
