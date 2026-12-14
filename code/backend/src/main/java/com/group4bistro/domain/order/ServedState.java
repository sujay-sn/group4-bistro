package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: concrete state.
 *
 * The food is on the table. A served order can no longer be cancelled, and it
 * moves to PAID only through checkout (pay), never by a plain advance.
 */
public class ServedState implements OrderState {

    @Override
    public String getName() {
        return "SERVED";
    }

    @Override
    public Optional<String> getNextStep() {
        return Optional.empty();
    }

    /** Nobody: a served order moves on only through checkout. */
    @Override
    public Set<StaffRole> getAdvanceRoles() {
        return Set.of();
    }

    @Override
    public void advance(Order order) {
        throw new IllegalStateException("A SERVED order becomes PAID only through checkout");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that has already been SERVED");
    }

    @Override
    public void pay(Order order) {
        order.transitionTo(new PaidState());
    }
}
