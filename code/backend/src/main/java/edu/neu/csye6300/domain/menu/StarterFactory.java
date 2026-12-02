package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: a concrete creator that produces Starter items.
 */
public class StarterFactory implements MenuItemFactory {

    @Override
    public MenuItem createItem(String id, String name, String description, double price, boolean vegetarian) {
        return new Starter(id, name, description, price, vegetarian);
    }
}