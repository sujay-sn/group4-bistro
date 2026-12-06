package com.group4bistro.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database row for one menu category. The tree shape is stored as a parent id
 * plus a position among siblings; MenuEntityMapper rebuilds the Composite.
 */
@Entity
@Table(name = "menu_category")
public class MenuCategoryEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    /** Null for the root category. */
    private String parentId;

    /** Position among all children (categories and items) of the parent. */
    private int position;

    public MenuCategoryEntity() {
    }

    public MenuCategoryEntity(String id, String name, String description, String parentId, int position) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentId = parentId;
        this.position = position;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getParentId() {
        return parentId;
    }

    public int getPosition() {
        return position;
    }
}
