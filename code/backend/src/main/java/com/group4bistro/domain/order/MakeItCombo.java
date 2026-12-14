package com.group4bistro.domain.order;

/**
 * Decorator pattern: concrete decorator. Turns the dish into a combo with a side and a drink.
 */
public class MakeItCombo extends AddOnDecorator {

    public static final String LABEL = "Combo";
    public static final double PRICE = 4.50;

    public MakeItCombo(OrderItem wrapped) {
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
