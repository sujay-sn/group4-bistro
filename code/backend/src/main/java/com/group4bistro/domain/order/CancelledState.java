package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: concrete state.
 *
 * The order was cancelled: the end of a cancelled lifecycle. No further move
 * is allowed (undoing a cancel uses Order.restoreState instead).
 */
public class CancelledState implements OrderState {

    @Override
    public String getName() {
        return "CANCELLED";
    }

    @Override
    public Optional<String> getNextStep() {
        return Optional.empty();
    }

    /** Nobody: a cancelled order is finished. */
    @Override
    public Set<StaffRole> getAdvanceRoles() {
        return Set.of();
    }

    @Override
    public void advance(Order order) {
        throw new IllegalStateException("Cannot advance an order that is already CANCELLED");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that is already CANCELLED");
    }

    @Override
    public void pay(Order order) {
        throw new IllegalStateException("Cannot pay for a CANCELLED order");
    }
}
