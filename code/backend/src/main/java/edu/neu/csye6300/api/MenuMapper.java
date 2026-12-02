package edu.neu.csye6300.api;

import edu.neu.csye6300.domain.menu.MenuComponent;
import edu.neu.csye6300.domain.menu.MenuItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts the domain menu tree into API responses, recursively,
 * so the domain classes never need JSON annotations.
 */
public class MenuMapper {

    private MenuMapper() {
    }

    public static MenuNodeResponse toResponse(MenuComponent component) {
        if (component instanceof MenuItem item) {
            return new MenuNodeResponse(
                    item.getId(), "ITEM", item.getName(), item.getDescription(),
                    item.getPrice(), item.getType().getDisplayName(), item.getStation(),
                    item.isVegetarian(), null, null);
        }
        List<MenuNodeResponse> children = new ArrayList<>();
        for (MenuComponent child : component.getChildren()) {
            children.add(toResponse(child));
        }
        return new MenuNodeResponse(
                component.getId(), "CATEGORY", component.getName(), component.getDescription(),
                null, null, null, null, component.countItems(), children);
    }
}