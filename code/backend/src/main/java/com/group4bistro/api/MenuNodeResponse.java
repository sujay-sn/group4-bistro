package com.group4bistro.api;

import java.util.List;

/**
 * JSON shape for one node of the menu tree.
 * Categories have kind "CATEGORY" and children; items have kind "ITEM" and a price.
 * Fields that do not apply to a node are null.
 */
public record MenuNodeResponse(
        String id,
        String kind,
        String name,
        String description,
        Double price,
        String itemType,
        String station,
        Boolean vegetarian,
        Integer itemCount,
        List<MenuNodeResponse> children) {
}