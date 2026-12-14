package com.group4bistro.domain.order;

/**
 * Decorator pattern: concrete decorator. Melted cheddar on top.
 */
public class ExtraCheese extends AddOnDecorator {

    public static final String LABEL = "Extra Cheese";
    public static final double PRICE = 1.50;

    public ExtraCheese(OrderItem wrapped) {
        super(wrapped);
    }

    @Override
    public String getLabel() {
        return LABEL;
    }

    @Override
    public String getDescription() {
        return getWrapped().getDescription() + " + " + LABEL;
    }

    @Override
    public double getPrice() {
        return getWrapped().getPrice() + PRICE;
    }
}
