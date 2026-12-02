package edu.neu.csye6300.domain.menu;

/**
 * Factory Method pattern: the creator interface.
 *
 * Client code (the menu seeder, and later the manager tools) asks a factory
 * for a MenuItem without ever calling new on a concrete dish class. Adding a
 * new kind of item means adding a new product and factory, without editing
 * existing ones (Open-Closed Principle).
 */
public interface MenuItemFactory {

    MenuItem createItem(String id, String name, String description, double price, boolean vegetarian);
}