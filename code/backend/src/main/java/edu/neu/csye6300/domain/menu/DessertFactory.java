package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: a concrete creator that produces Dessert items.
 */
public class DessertFactory implements MenuItemFactory {

    @Override
    public MenuItem createItem(String id, String name, String description, double price, boolean vegetarian) {
        return new Dessert(id, name, description, price, vegetarian);
    }
}