package com.group4bistro.domain.kitchen;

/**
 * Command pattern: a request to the kitchen wrapped as an object, so it can
 * be queued, executed later, and undone.
 */
public interface OrderCommand {

    void execute();

    void undo();

    /** Short description for logs and the demo, e.g. "Send order ORD-1 to kitchen". */
    String describe();
}