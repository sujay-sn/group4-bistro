package com.group4bistro.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to menu item rows. */
public interface MenuItemJpaRepository extends JpaRepository<MenuItemEntity, String> {
}