package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: a concrete product.
 * Desserts, prepared at the pastry station.
 */
public class Dessert extends MenuItem {

    public Dessert(String id, String name, String description, double price, boolean vegetarian) {
        super(id, name, description, price, vegetarian);
    }

    @Override
    public ItemType getType() {
        return ItemType.DESSERT;
    }

    @Override
    public String getStation() {
        return "Pastry";
    }
}