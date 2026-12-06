package com.group4bistro.domain.order;

/**
 * The add-ons a customer can order, keyed by the codes the API accepts
 * (EXTRA_CHEESE, MAKE_IT_COMBO, EXTRA_SPICY). Each one knows which
 * Decorator to wrap an item in, so callers never pick decorator classes
 * by hand.
 */
public enum AddOn {
    EXTRA_CHEESE,
    MAKE_IT_COMBO,
    EXTRA_SPICY;

    /** Wraps the item in this add-on's decorator. */
    public OrderItem applyTo(OrderItem item) {
        return switch (this) {
            case EXTRA_CHEESE -> new ExtraCheese(item);
            case MAKE_IT_COMBO -> new MakeItCombo(item);
            case EXTRA_SPICY -> new ExtraSpicy(item);
        };
    }

    /** Display name, as it appears in an item's description, e.g. "Extra Cheese". */
    public String getLabel() {
        return switch (this) {
            case EXTRA_CHEESE -> ExtraCheese.LABEL;
            case MAKE_IT_COMBO -> MakeItCombo.LABEL;
            case EXTRA_SPICY -> ExtraSpicy.LABEL;
        };
    }

    /** What this add-on adds to an item's price. */
    public double getPrice() {
        return switch (this) {
            case EXTRA_CHEESE -> ExtraCheese.PRICE;
            case MAKE_IT_COMBO -> MakeItCombo.PRICE;
            case EXTRA_SPICY -> ExtraSpicy.PRICE;
        };
    }

    /** Looks up an add-on by its API code; throws IllegalArgumentException for an unknown code. */
    public static AddOn fromCode(String code) {
        if (code != null) {
            for (AddOn addOn : values()) {
                if (addOn.name().equalsIgnoreCase(code.trim())) {
                    return addOn;
                }
            }
        }
        throw new IllegalArgumentException("Unknown add-on code: " + code);
    }
}
