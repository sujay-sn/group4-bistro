package com.group4bistro.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Spring Data access to order rows. */
public interface OrderJpaRepository extends JpaRepository<OrderEntity, String> {

    /** Every order, oldest first. */
    List<OrderEntity> findAllByOrderByPlacedAtAscIdAsc();
}