package com.group4bistro.domain.order;

import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.auth.StaffRole;

/**
 * State pattern: one class per order status (Placed, Preparing, Ready,
 * Served, Paid, Cancelled). Each state decides which moves are allowed and
 * throws IllegalStateException for an invalid one, e.g. cancelling an order
 * that has already been served. Each state also says what its next move is
 * called and which staff roles may make it: the kitchen starts cooking and
 * marks an order ready, the waiter serves it. Order holds its current
 * OrderState and delegates advance() and cancel() to it, so neither Order nor
 * the facade has an if-else on status.
 */
public interface OrderState {

    /** Status name shown in the API and demo, e.g. "PREPARING". */
    String getName();

    /** What advancing from this status means, e.g. "start cooking"; empty if no plain advance is allowed. */
    Optional<String> getNextStep();

    /** The staff roles that may advance an order out of this status; empty if no plain advance is allowed. */
    Set<StaffRole> getAdvanceRoles();

    /** Moves the order to its next status. */
    void advance(Order order);

    /** Cancels the order if this status allows it. */
    void cancel(Order order);

    /** Marks the order paid. Only checkout calls this, and only a SERVED order allows it. */
    void pay(Order order);
}
