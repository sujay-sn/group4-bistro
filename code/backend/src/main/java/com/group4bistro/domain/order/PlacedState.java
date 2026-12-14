package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: concrete state.
 *
 * The order has been taken but the kitchen has not accepted it yet. Advancing
 * means the kitchen accepted it; it can still be cancelled.
 */
public class PlacedState implements OrderState {

    @Override
    public String getName() {
        return "PLACED";
    }

    @Override
    public Optional<String> getNextStep() {
        return Optional.of("start cooking");
    }

    /** Only the kitchen accepts an order and starts cooking it. */
    @Override
    public Set<StaffRole> getAdvanceRoles() {
        return Set.of(StaffRole.CHEF, StaffRole.MANAGER);
    }

    @Override
    public void advance(Order order) {
        order.transitionTo(new PreparingState());
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState());
    }

    @Override
    public void pay(Order order) {
        throw new IllegalStateException("Cannot pay for an order that is still PLACED; it must be SERVED first");
    }
}
