package com.group4bistro.domain.order;

/**
 * Turns a stored status name such as "PREPARING" back into its state object,
 * so an order loaded from the database continues from where it was.
 */
public class OrderStates {

    private OrderStates() {
    }

    /** The state for a status name; throws IllegalArgumentException for an unknown name. */
    public static OrderState fromName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Unknown order status: null");
        }
        return switch (name.trim().toUpperCase()) {
            case "PLACED" -> new PlacedState();
            case "PREPARING" -> new PreparingState();
            case "READY" -> new ReadyState();
            case "SERVED" -> new ServedState();
            case "PAID" -> new PaidState();
            case "CANCELLED" -> new CancelledState();
            default -> throw new IllegalArgumentException("Unknown order status: " + name);
        };
    }
}
