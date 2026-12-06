package com.group4bistro.domain.order;

/**
 * State pattern: concrete state.
 *
 * The food is on the table. Advancing means the bill was paid; a served order
 * can no longer be cancelled.
 */
public class ServedState implements OrderState {

    @Override
    public String getName() {
        return "SERVED";
    }

    @Override
    public void advance(Order order) {
        order.transitionTo(new PaidState());
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that has already been SERVED");
    }
}
