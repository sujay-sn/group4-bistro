package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape for one item on an order. description and price include the
 * add-ons. name and basePrice are the plain dish, and addOns lists each add-on
 * decorator wrapped around it, in the order it was applied, with what it adds
 * to the price, so a ticket can print every add-on on its own line.
 */
public record OrderLineResponse(String description, double price, String name, double basePrice,
        List<AddOnLine> addOns) {

    /** One add-on on an item: its label and what it adds to the price. */
    public record AddOnLine(String label, double price) {
    }
}
