package edu.neu.csye6300.domain.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MenuCompositeTests {

    private final MenuCategory menu = new MenuSeeder().buildDefaultMenu();

    @Test
    public void countsEveryDishInNestedCategories() {
        assertEquals(13, menu.countItems());
    }

    @Test
    public void findsAnItemInsideANestedCategory() {
        MenuItem salmon = menu.findItem("M204").orElseThrow();
        assertEquals("Grilled Salmon", salmon.getName());
        assertEquals(ItemType.MAIN_COURSE, salmon.getType());
    }

    @Test
    public void returnsEmptyForAnUnknownItem() {
        assertTrue(menu.findItem("NOPE").isEmpty());
    }

    @Test
    public void leafRejectsChildren() {
        MenuItem bread = menu.findItem("S101").orElseThrow();
        assertThrows(UnsupportedOperationException.class,
                () -> bread.add(new MenuCategory("C-X", "X", "")));
    }

    @Test
    public void factoriesCreateTheirOwnProductType() {
        assertInstanceOf(Beverage.class,
                new BeverageFactory().createItem("B1", "Tea", "", 2.0, true));
        assertInstanceOf(Dessert.class,
                new DessertFactory().createItem("D1", "Pie", "", 5.0, true));
    }

}