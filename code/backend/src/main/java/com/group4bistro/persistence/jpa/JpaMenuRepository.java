package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.menu.MenuSeeder;
import com.group4bistro.persistence.MenuRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Database-backed menu storage. On first use it seeds the menu if the tables
 * are empty, then loads the rows and rebuilds the Composite tree once. The
 * menu does not change while the app runs, so the tree is kept after loading.
 *
 * Marked @Primary so Spring uses it instead of InMemoryMenuRepository, which
 * stays available for plain unit tests.
 */
@Repository
@Primary
public class JpaMenuRepository implements MenuRepository {

    private final MenuCategoryJpaRepository categoryRows;
    private final MenuItemJpaRepository itemRows;
    private final MenuEntityMapper mapper = new MenuEntityMapper();
    private MenuCategory menu;

    public JpaMenuRepository(MenuCategoryJpaRepository categoryRows, MenuItemJpaRepository itemRows) {
        this.categoryRows = categoryRows;
        this.itemRows = itemRows;
    }

    @Override
    public synchronized MenuCategory getMenu() {
        if (menu == null) {
            if (categoryRows.count() == 0) {
                seed();
            }
            menu = mapper.toDomain(categoryRows.findAll(), itemRows.findAll());
        }
        return menu;
    }

    @Override
    public Optional<MenuItem> findItemById(String itemId) {
        return getMenu().findItem(itemId);
    }

    private void seed() {
        List<MenuCategoryEntity> categories = new ArrayList<>();
        List<MenuItemEntity> items = new ArrayList<>();
        mapper.toEntities(new MenuSeeder().buildDefaultMenu(), categories, items);
        categoryRows.saveAll(categories);
        itemRows.saveAll(items);
    }
}
