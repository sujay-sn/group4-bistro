package com.group4bistro.domain.order;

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
