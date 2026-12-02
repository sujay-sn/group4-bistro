package com.group4bistro.persistence;

import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;

import java.util.Optional;

/**
 * Storage for the menu, behind an interface so the rest of the app never
 * knows where the menu lives. Milestone 1 uses InMemoryMenuRepository;
 * Milestone 2 adds a database-backed version without touching the facade.
 */
public interface MenuRepository {

    MenuCategory getMenu();

    Optional<MenuItem> findItemById(String itemId);
}