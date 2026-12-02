package edu.neu.csye6300.domain.menu;

import java.util.Optional;

/**
 * Composite pattern: the leaf.
 *
 * Also the abstract product for the Factory Method pattern. Each concrete
 * subclass (Starter, MainCourse, Dessert, Beverage) is created by its own
 * factory and knows which kitchen station prepares it.
 */
public abstract class MenuItem extends MenuComponent {

    private final double price;
    private final boolean vegetarian;

    public MenuItem(String id, String name, String description, double price, boolean vegetarian) {
        super(id, name, description);
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative for " + name);
        }
        this.price = price;
        this.vegetarian = vegetarian;
    }

    public double getPrice() {
        return price;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    /** The course this item belongs to. */
    public abstract ItemType getType();

    /** The kitchen station that prepares this item; used later for kitchen routing. */
    public abstract String getStation();

    @Override
    public boolean isCategory() {
        return false;
    }

    @Override
    public Optional<MenuItem> findItem(String itemId) {
        return getId().equals(itemId) ? Optional.of(this) : Optional.empty();
    }

    @Override
    public int countItems() {
        return 1;
    }

    @Override
    public String render(String indent) {
        String label = getName() + (vegetarian ? " (v)" : "");
        return String.format("%s%-30s $%6.2f   [%s]%n", indent, label, price, getId());
    }
}
