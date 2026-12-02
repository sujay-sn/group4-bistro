package edu.neu.csye6300.domain.menu;

import java.util.List;
import java.util.Optional;

/**
 * Composite pattern: the component type.
 *
 * Both menu categories (composites) and menu items (leaves) extend this class,
 * so client code can work with a whole menu tree, a sub-category, or a single
 * dish through the same interface.
 */
public abstract class MenuComponent {

    private final String id;
    private final String name;
    private final String description;

    public MenuComponent(String id, String name, String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Menu component id is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Menu component name is required");
        }
        this.id = id;
        this.name = name;
        this.description = description == null ? "" : description;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /** True for categories (composites), false for items (leaves). */
    public abstract boolean isCategory();

    /** Renders this component and everything beneath it as an indented tree. */
    public abstract String render(String indent);

    /** Searches this component and all of its descendants for an item with the given id. */
    public abstract Optional<MenuItem> findItem(String itemId);

    /** Counts the menu items (leaves) in this subtree. */
    public abstract int countItems();

    /** Only categories can hold children; items reject this. */
    public void add(MenuComponent component) {
        throw new UnsupportedOperationException(getName() + " is a menu item and cannot contain other menu components");
    }

    /** Only categories can hold children; items reject this. */
    public void remove(MenuComponent component) {
        throw new UnsupportedOperationException(getName() + " is a menu item and has no children to remove");
    }

    /** Items have no children, so the default is an empty list. */
    public List<MenuComponent> getChildren() {
        return List.of();
    }
}
