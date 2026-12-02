package com.group4bistro.domain.menu;

/**
 * Factory Method pattern: a concrete product.
 * Main dishes, prepared on the main line.
 */
public class MainCourse extends MenuItem {

    public MainCourse(String id, String name, String description, double price, boolean vegetarian) {
        super(id, name, description, price, vegetarian);
    }

    @Override
    public ItemType getType() {
        return ItemType.MAIN_COURSE;
    }

    @Override
    public String getStation() {
        return "Main line";
    }
}