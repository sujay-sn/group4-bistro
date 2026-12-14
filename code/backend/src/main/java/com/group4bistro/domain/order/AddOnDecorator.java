package com.group4bistro.domain.order;

/**
 * Decorator pattern: abstract decorator.
 *
 * IS-A OrderItem, so it can go anywhere an OrderItem can, and HAS-A wrapped
 * OrderItem that it forwards to. Concrete add-ons override getDescription()
 * and getPrice() to add their own part on top of the wrapped item. Because
 * the wrapped item may itself be a decorator, add-ons stack in any order.
 */
public abstract class AddOnDecorator implements OrderItem {

    private final OrderItem wrapped;

    public AddOnDecorator(OrderItem wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("An add-on needs an item to wrap");
        }
        this.wrapped = wrapped;
    }

    /** The item this add-on decorates (a plain dish or another add-on). */
    public OrderItem getWrapped() {
        return wrapped;
    }

    /** This add-on's own name, e.g. "Extra Cheese", so a ticket can print it on its own line. */
    public abstract String getLabel();

    @Override
    public String getDescription() {
        return wrapped.getDescription();
    }

    @Override
    public double getPrice() {
        return wrapped.getPrice();
    }
}
