package com.group4bistro.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database row for one line of an order: a dish plus the add-ons applied to
 * it, innermost first, as comma-separated codes (e.g. "EXTRA_CHEESE,MAKE_IT_COMBO").
 */
@Entity
@Table(name = "order_line")
public class OrderLineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String menuItemId;

    @Column(nullable = false)
    private String addOnCodes;

    public OrderLineEntity() {
    }

    public OrderLineEntity(String menuItemId, String addOnCodes) {
        this.menuItemId = menuItemId;
        this.addOnCodes = addOnCodes;
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public String getAddOnCodes() {
        return addOnCodes;
    }
}
