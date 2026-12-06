package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.menu.BeverageFactory;
import com.group4bistro.domain.menu.DessertFactory;
import com.group4bistro.domain.menu.ItemType;
import com.group4bistro.domain.menu.MainCourseFactory;
import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuComponent;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.menu.MenuItemFactory;
import com.group4bistro.domain.menu.StarterFactory;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Converts between the Composite menu tree and flat database rows.
 *
 * Saving walks the tree and records each node's parent and position. Loading
 * rebuilds the tree in the same order, creating every dish through the
 * factory for its item type (Factory Method), so no code here calls new on a
 * dish class.
 */
public class MenuEntityMapper {

    private final Map<ItemType, MenuItemFactory> factories = new EnumMap<>(ItemType.class);

    public MenuEntityMapper() {
        factories.put(ItemType.STARTER, new StarterFactory());
        factories.put(ItemType.MAIN_COURSE, new MainCourseFactory());
        factories.put(ItemType.DESSERT, new DessertFactory());
        factories.put(ItemType.BEVERAGE, new BeverageFactory());
    }

    /** Flattens the tree under root into category rows and item rows. */
    public void toEntities(MenuCategory root, List<MenuCategoryEntity> categories, List<MenuItemEntity> items) {
        categories.add(new MenuCategoryEntity(root.getId(), root.getName(), root.getDescription(), null, 0));
        flatten(root, categories, items);
    }

    private void flatten(MenuCategory parent, List<MenuCategoryEntity> categories, List<MenuItemEntity> items) {
        int position = 0;
        for (MenuComponent child : parent.getChildren()) {
            if (child instanceof MenuCategory category) {
                categories.add(new MenuCategoryEntity(category.getId(), category.getName(),
                        category.getDescription(), parent.getId(), position));
                flatten(category, categories, items);
            } else if (child instanceof MenuItem item) {
                items.add(new MenuItemEntity(item.getId(), parent.getId(), position, item.getName(),
                        item.getDescription(), item.getPrice(), item.isVegetarian(), item.getType()));
            }
            position++;
        }
    }

    /** Rebuilds the Composite tree from rows; returns the root category. */
    public MenuCategory toDomain(List<MenuCategoryEntity> categories, List<MenuItemEntity> items) {
        Map<String, MenuCategory> categoriesById = new HashMap<>();
        String rootId = null;
        for (MenuCategoryEntity row : categories) {
            categoriesById.put(row.getId(), new MenuCategory(row.getId(), row.getName(), row.getDescription()));
            if (row.getParentId() == null) {
                rootId = row.getId();
            }
        }
        if (rootId == null) {
            throw new IllegalStateException("The stored menu has no root category");
        }

        Map<String, TreeMap<Integer, MenuComponent>> childrenByParent = new HashMap<>();
        for (MenuCategoryEntity row : categories) {
            if (row.getParentId() != null) {
                childrenByParent.computeIfAbsent(row.getParentId(), id -> new TreeMap<>())
                        .put(row.getPosition(), categoriesById.get(row.getId()));
            }
        }
        for (MenuItemEntity row : items) {
            MenuItem item = factories.get(row.getItemType()).createItem(
                    row.getId(), row.getName(), row.getDescription(), row.getPrice(), row.isVegetarian());
            childrenByParent.computeIfAbsent(row.getCategoryId(), id -> new TreeMap<>())
                    .put(row.getPosition(), item);
        }

        for (Map.Entry<String, TreeMap<Integer, MenuComponent>> entry : childrenByParent.entrySet()) {
            MenuCategory parent = categoriesById.get(entry.getKey());
            if (parent == null) {
                throw new IllegalStateException("A stored menu row points at unknown category " + entry.getKey());
            }
            for (MenuComponent child : entry.getValue().values()) {
                parent.add(child);
            }
        }
        return categoriesById.get(rootId);
    }
}
