package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: a concrete creator that produces Beverage items.
 */
public class BeverageFactory implements MenuItemFactory {

    @Override
    public MenuItem createItem(String id, String name, String description, double price, boolean vegetarian) {
        return new Beverage(id, name, description, price, vegetarian);
    }
}