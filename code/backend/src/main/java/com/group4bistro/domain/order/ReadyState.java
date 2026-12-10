package com.group4bistro.domain.order;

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
