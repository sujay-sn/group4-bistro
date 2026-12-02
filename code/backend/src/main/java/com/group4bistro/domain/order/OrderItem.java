package com.group4bistro.domain.order;

/**
 * SHARED CONTRACT. Owner: Sakshi (Milestone 1).
 *
 * Anything that can sit on an order: a plain dish, or a dish wrapped in
 * add-on decorators (extra cheese, make it a combo, ...). The Decorator
 * pattern builds on this interface: each add-on IS-A OrderItem and HAS-A
 * wrapped OrderItem, adding to the description and price.
 */
public interface OrderItem {

    /** Human-readable description, e.g. "Classic Cheeseburger + Extra Cheese". */
    String getDescription();

    /** Price including any add-ons. */
    double getPrice();
}
