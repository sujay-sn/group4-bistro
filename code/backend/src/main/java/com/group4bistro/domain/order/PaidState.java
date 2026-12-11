package com.group4bistro.domain.order;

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
