package edu.neu.csye6300.persistence;

import edu.neu.csye6300.domain.menu.MenuCategory;
import edu.neu.csye6300.domain.menu.MenuItem;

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