package edu.neu.csye6300.domain.order;

/**
 * SHARED CONTRACT. Owner: Sakshi (Milestone 1).
 *
 * State pattern: one class per order status (Placed, Preparing, Ready,
 * Served, Paid, Cancelled). Each state decides which moves are allowed and
 * throws IllegalStateException for an invalid one, e.g. cancelling an order
 * that has already been served. Order holds its current OrderState and
 * delegates advance() and cancel() to it, so Order itself has no if-else
 * on status.
 */
public interface OrderState {

    /** Status name shown in the API and demo, e.g. "PREPARING". */
    String getName();

    /** Moves the order to its next status. */
    void advance(Order order);

    /** Cancels the order if this status allows it. */
    void cancel(Order order);
}
