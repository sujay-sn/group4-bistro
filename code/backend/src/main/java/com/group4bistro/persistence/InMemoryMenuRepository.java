package com.group4bistro.persistence;

import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.menu.MenuSeeder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Milestone 1 storage: the menu tree is built once at startup and kept in memory.
 */
@Repository
public class InMemoryMenuRepository implements MenuRepository {

    private final MenuCategory menu;

    public InMemoryMenuRepository() {
        this.menu = new MenuSeeder().buildDefaultMenu();
    }

    @Override
    public MenuCategory getMenu() {
        return menu;
    }

    @Override
    public Optional<MenuItem> findItemById(String itemId) {
        return menu.findItem(itemId);
    }
}