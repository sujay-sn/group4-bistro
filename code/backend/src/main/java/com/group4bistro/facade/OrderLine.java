package com.group4bistro.facade;

import java.util.List;

/**
 * One line of a new order as the facade receives it: a menu item id plus
 * the add-on codes to apply to it, e.g. ("M203", ["EXTRA_CHEESE"]).
 */
public record OrderLine(String menuItemId, List<String> addOns) {
}
