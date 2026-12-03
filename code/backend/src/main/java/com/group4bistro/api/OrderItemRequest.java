package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape for one item in POST /api/orders: a menu item id and its add-on codes.
 */
public record OrderItemRequest(String menuItemId, List<String> addOns) {
}
