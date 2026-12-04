package com.group4bistro.domain.order;

import com.group4bistro.domain.menu.MenuItem;

/**
 * Decorator pattern: concrete component.
 *
 * A plain dish on an order, wrapping a MenuItem from the menu. Add-on
 * decorators wrap this (or another decorator) to extend the description
 * and the price.
 */
public class BaseOrderItem implements OrderItem {

    private final MenuItem menuItem;

    public BaseOrderItem(MenuItem menuItem) {
        if (menuItem == null) {
            throw new IllegalArgumentException("A menu item is required");
        }
        this.menuItem = menuItem;
    }

    /** The menu dish underneath any add-ons; the kitchen uses it for station routing. */
    public MenuItem getMenuItem() {
        return menuItem;
    }

    @Override
    public String getDescription() {
        return menuItem.getName();
    }

    @Override
    public double getPrice() {
        return menuItem.getPrice();
    }
}
