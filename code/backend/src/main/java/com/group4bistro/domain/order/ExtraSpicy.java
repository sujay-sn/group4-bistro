package com.group4bistro.domain.order;

/**
 * Decorator pattern: concrete decorator. Adds a house chili blend.
 */
public class ExtraSpicy extends AddOnDecorator {

    public static final double PRICE = 0.75;

    public ExtraSpicy(OrderItem wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return getWrapped().getDescription() + " + Extra Spicy";
    }

    @Override
    public double getPrice() {
        return getWrapped().getPrice() + PRICE;
    }
}
