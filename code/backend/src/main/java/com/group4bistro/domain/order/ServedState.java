package com.group4bistro.domain.order;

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
