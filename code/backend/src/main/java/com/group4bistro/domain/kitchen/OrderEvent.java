package com.group4bistro.domain.kitchen;

/**
 * SHARED CONTRACT. Owner: Ganesh (Milestone 1).
 *
 * What happened to an order, passed to every OrderObserver. Milestone 2 adds
 * the lifecycle events that come with the Order State machine.
 */
public enum OrderEvent {
    SENT_TO_KITCHEN,
    CANCELLED,
    SEND_UNDONE,
    CANCEL_UNDONE
}