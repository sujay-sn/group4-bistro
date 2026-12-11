package com.group4bistro.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to menu category rows. */
public interface MenuCategoryJpaRepository extends JpaRepository<MenuCategoryEntity, String> {
}