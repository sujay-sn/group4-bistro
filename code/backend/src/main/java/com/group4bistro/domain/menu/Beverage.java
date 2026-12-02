package com.group4bistro.domain.menu;

/**
 * Factory Method pattern: a concrete product.
 * Drinks, prepared at the bar.
 */
public class Beverage extends MenuItem {

    public Beverage(String id, String name, String description, double price, boolean vegetarian) {
        super(id, name, description, price, vegetarian);
    }

    @Override
    public ItemType getType() {
        return ItemType.BEVERAGE;
    }

    @Override
    public String getStation() {
        return "Bar";
    }
}