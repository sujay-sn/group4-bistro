package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: concrete state.
 *
 * The bill is paid: the end of a normal lifecycle. No further move is allowed.
 */
public class PaidState implements OrderState {

    @Override
    public String getName() {
        return "PAID";
    }

    @Override
    public Optional<String> getNextStep() {
        return Optional.empty();
    }

    /** Nobody: a paid order is finished. */
    @Override
    public Set<StaffRole> getAdvanceRoles() {
        return Set.of();
    }

    @Override
    public void advance(Order order) {
        throw new IllegalStateException("Cannot advance an order that is already PAID");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that is already PAID");
    }

    @Override
    public void pay(Order order) {
        throw new IllegalStateException("Order is already PAID");
    }
}
