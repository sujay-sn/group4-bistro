package com.group4bistro.domain.menu;

/**
 * The course a menu item belongs to.
 */
public enum ItemType {
    STARTER("Starter"),
    MAIN_COURSE("Main course"),
    DESSERT("Dessert"),
    BEVERAGE("Beverage");

    private final String displayName;

    private ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}