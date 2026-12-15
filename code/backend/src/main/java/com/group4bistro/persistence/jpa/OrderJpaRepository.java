package com.group4bistro.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/** Spring Data access to order rows. */
public interface OrderJpaRepository extends JpaRepository<OrderEntity, String> {

    /** Every order, oldest first. */
    List<OrderEntity> findAllByOrderByPlacedAtAscIdAsc();

    /** Every order id, without loading the orders. */
    @Query("select o.id from OrderEntity o")
    List<String> findAllIds();

    /** Orders that are in the kitchen, oldest arrival first (ties in placing order). */
    List<OrderEntity> findBySentAtIsNotNullOrderBySentAtAscPlacedAtAscIdAsc();
}
