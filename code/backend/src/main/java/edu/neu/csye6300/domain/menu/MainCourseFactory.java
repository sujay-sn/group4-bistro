package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: a concrete creator that produces MainCourse items.
 */
public class MainCourseFactory implements MenuItemFactory {

    @Override
    public MenuItem createItem(String id, String name, String description, double price, boolean vegetarian) {
        return new MainCourse(id, name, description, price, vegetarian);
    }
}