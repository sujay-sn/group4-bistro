package com.group4bistro.domain.kitchen;

/**
 * What happened to an order, passed to every OrderObserver. STATUS_CHANGED
 * covers every move through the order's states (PREPARING, READY, SERVED);
 * observers read the new status from the order itself.
 */
public enum OrderEvent {
    SENT_TO_KITCHEN,
    CANCELLED,
    SEND_UNDONE,
    CANCEL_UNDONE,
    STATUS_CHANGED
}