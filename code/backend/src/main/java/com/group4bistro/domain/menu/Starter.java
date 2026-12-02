package com.group4bistro.domain.menu;

/**
 * Factory Method pattern: a concrete product.
 * Small plates and soups, prepared at the prep station.
 */
public class Starter extends MenuItem {

    public Starter(String id, String name, String description, double price, boolean vegetarian) {
        super(id, name, description, price, vegetarian);
    }

    @Override
    public ItemType getType() {
        return ItemType.STARTER;
    }

    @Override
    public String getStation() {
        return "Prep station";
    }
}