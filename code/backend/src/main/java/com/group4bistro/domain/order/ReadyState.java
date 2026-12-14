package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: concrete state.
 *
 * The food is ready at the pass. Advancing means it reached the table; this is
 * the last point at which it can be cancelled.
 */
public class ReadyState implements OrderState {

    @Override
    public String getName() {
        return "READY";
    }

    @Override
    public Optional<String> getNextStep() {
        return Optional.of("mark served");
    }

    /** Only the floor staff take the food to the table. */
    @Override
    public Set<StaffRole> getAdvanceRoles() {
        return Set.of(StaffRole.WAITER, StaffRole.MANAGER);
    }

    @Override
    public void advance(Order order) {
        order.transitionTo(new ServedState());
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState());
    }

    @Override
    public void pay(Order order) {
        throw new IllegalStateException("Cannot pay for an order that is READY but not yet SERVED");
    }
}
