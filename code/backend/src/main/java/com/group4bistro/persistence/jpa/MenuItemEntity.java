package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.menu.ItemType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database row for one dish. The item type decides which MenuItemFactory
 * rebuilds it, so loading the menu goes through the Factory Method pattern.
 */
@Entity
@Table(name = "menu_item")
public class MenuItemEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String categoryId;

    /** Position among all children (categories and items) of the category. */
    private int position;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    private double price;

    private boolean vegetarian;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemType itemType;

    public MenuItemEntity() {
    }

    public MenuItemEntity(String id, String categoryId, int position, String name, String description,
                          double price, boolean vegetarian, ItemType itemType) {
        this.id = id;
        this.categoryId = categoryId;
        this.position = position;
        this.name = name;
        this.description = description;
        this.price = price;
        this.vegetarian = vegetarian;
        this.itemType = itemType;
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public int getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public ItemType getItemType() {
        return itemType;
    }
}
