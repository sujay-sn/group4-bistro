package edu.neu.csye6300.domain.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Composite pattern: the composite.
 *
 * A category holds any mix of sub-categories and items, e.g.
 * Mains contains Pasta and From the Grill, which contain the actual dishes.
 * Every operation delegates recursively to the children.
 */
public class MenuCategory extends MenuComponent {

    private final List<MenuComponent> children = new ArrayList<>();

    public MenuCategory(String id, String name, String description) {
        super(id, name, description);
    }

    @Override
    public boolean isCategory() {
        return true;
    }

    @Override
    public void add(MenuComponent component) {
        Objects.requireNonNull(component, "Cannot add a null menu component");
        if (component == this) {
            throw new IllegalArgumentException("A category cannot contain itself");
        }
        children.add(component);
    }

    @Override
    public void remove(MenuComponent component) {
        children.remove(component);
    }

    @Override
    public List<MenuComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public Optional<MenuItem> findItem(String itemId) {
        for (MenuComponent child : children) {
            Optional<MenuItem> found = child.findItem(itemId);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    @Override
    public int countItems() {
        int total = 0;
        for (MenuComponent child : children) {
            total += child.countItems();
        }
        return total;
    }

    @Override
    public String render(String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent)
          .append(getName().toUpperCase())
          .append(" (")
          .append(countItems())
          .append(countItems() == 1 ? " item)" : " items)")
          .append(System.lineSeparator());
        for (MenuComponent child : children) {
            sb.append(child.render(indent + "    "));
        }
        return sb.toString();
    }
}
