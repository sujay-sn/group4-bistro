package edu.neu.csye6300.demo;

import edu.neu.csye6300.domain.menu.BeverageFactory;
import edu.neu.csye6300.domain.menu.DessertFactory;
import edu.neu.csye6300.domain.menu.MainCourseFactory;
import edu.neu.csye6300.domain.menu.MenuCategory;
import edu.neu.csye6300.domain.menu.MenuItem;
import edu.neu.csye6300.domain.menu.MenuItemFactory;
import edu.neu.csye6300.domain.menu.StarterFactory;
import edu.neu.csye6300.facade.RestaurantFacade;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Console demo for the menu subsystem: Composite and Factory Method. Owner: Sujay.
 */
@Component
@Order(10)
public class MenuPatternDemo implements PatternDemo {

    private final RestaurantFacade facade;

    public MenuPatternDemo(RestaurantFacade facade) {
        this.facade = facade;
    }

    @Override
    public String getTitle() {
        return "Menu: Composite + Factory Method";
    }

    @Override
    public void run() {
        MenuCategory menu = facade.getMenu();

        System.out.println("Composite: the whole menu is one tree, rendered by a single call on the root category.");
        System.out.println();
        System.out.print(menu.render("  "));
        System.out.println();

        System.out.println("Composite: countItems() recurses through every category and finds "
                + menu.countItems() + " dishes.");

        facade.findMenuItem("M204").ifPresent(item -> System.out.printf(
                "Composite: findItem(\"M204\") searched the nested categories and found %s ($%.2f, made on the %s).%n",
                item.getName(), item.getPrice(), item.getStation()));

        MenuItem leaf = menu.findItem("S101").orElseThrow();
        try {
            leaf.add(new MenuCategory("C-TEST", "Test", "Should be rejected"));
        } catch (UnsupportedOperationException e) {
            System.out.println("Composite: a leaf refuses children. " + e.getMessage() + ".");
        }

        System.out.println();
        System.out.println("Factory Method: each factory creates its own product type, and the caller never uses new on a dish class.");
        List<MenuItemFactory> factories = List.of(
                new StarterFactory(),
                new MainCourseFactory(),
                new DessertFactory(),
                new BeverageFactory());
        List<String> sampleNames = List.of("Bruschetta", "Mushroom Risotto", "Tiramisu", "Mango Smoothie");
        for (int i = 0; i < factories.size(); i++) {
            MenuItemFactory factory = factories.get(i);
            MenuItem sample = factory.createItem("DEMO-" + i, sampleNames.get(i), "Demo item", 9.99, true);
            System.out.printf("  %-18s created %-17s as a %-10s (station: %s)%n",
                    factory.getClass().getSimpleName(), sample.getName(),
                    sample.getClass().getSimpleName(), sample.getStation());
        }
    }
}
