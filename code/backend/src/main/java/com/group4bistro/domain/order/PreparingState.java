package com.group4bistro.domain.order;

/**
 * State pattern: concrete state.
 *
 * The kitchen is cooking the order. Advancing means the food is ready; it can
 * still be cancelled.
 */
public class PreparingState implements OrderState {

    @Override
    public String getName() {
        return "PREPARING";
    }

    @Override
    public void advance(Order order) {
        order.transitionTo(new ReadyState());
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState());
    }

    @Override
    public void pay(Order order) {
        throw new IllegalStateException("Cannot pay for an order that is still PREPARING; it must be SERVED first");
    }
}
