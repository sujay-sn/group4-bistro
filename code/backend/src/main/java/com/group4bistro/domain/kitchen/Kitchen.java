package com.group4bistro.domain.kitchen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: the invoker, and the receiver the commands act on.
 * * Observer pattern: the subject that observers attach to.
 *
 * As the invoker, the kitchen takes OrderCommand objects, holds them in a
 * pending queue, runs them in arrival order, and keeps every executed command
 * on a history stack so the most recent one can be undone. It never needs to
 * know what a command actually does.
 *
 * As the receiver, it owns the list of active tickets (orders being cooked),
 * which the commands change through addTicket and removeTicket.
 *
 * Only RestaurantFacade creates the kitchen. In Milestone 2 it becomes a
 * Singleton (private constructor plus getInstance()).
 */
public class Kitchen {

    private final Deque<OrderCommand> pending = new ArrayDeque<>();
    private final Deque<OrderCommand> history = new ArrayDeque<>();
    private final List<Order> activeTickets = new ArrayList<>();
    private final List<OrderObserver> observers = new ArrayList<>();

    public Kitchen() {
    }

    // Invoker side

    /** Queues a command without running it yet. */
    public void submit(OrderCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Cannot submit a null command");
        }
        pending.addLast(command);
    }

    /** Runs every queued command in the order it arrived and records each one for undo. */
    public void runPending() {
        while (!pending.isEmpty()) {
            OrderCommand command = pending.removeFirst();
            command.execute();
            history.push(command);
        }
    }

    /** Queues a command and runs the queue straight away. */
    public void execute(OrderCommand command) {
        submit(command);
        runPending();
    }

    /** Undoes the most recently executed command, if there is one, and returns it. */
    public Optional<OrderCommand> undoLast() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        OrderCommand last = history.pop();
        last.undo();
        return Optional.of(last);
    }

    /** Commands waiting to run, oldest first. */
    public List<OrderCommand> getPendingCommands() {
        return List.copyOf(pending);
    }

    /** Executed commands, most recent first. */
    public List<OrderCommand> getHistory() {
        return List.copyOf(history);
    }

    // Receiver side

    /** Puts an order on the kitchen's ticket list. */
    public void addTicket(Order order) {
        addTicket(order, activeTickets.size());
    }

    /** Puts an order back at a given position, used when a cancel is undone. */
    public void addTicket(Order order, int position) {
        if (hasTicket(order.getId())) {
            throw new IllegalStateException("Order " + order.getId() + " is already in the kitchen");
        }
        activeTickets.add(Math.min(position, activeTickets.size()), order);
    }

    /** Takes an order off the ticket list and returns where it was, so an undo can restore it. */
        /** Takes an order off the ticket list and returns where it was, so an undo can restore it. */
    public int removeTicket(Order order) {
        for (int position = 0; position < activeTickets.size(); position++) {
            if (activeTickets.get(position).getId().equals(order.getId())) {
                activeTickets.remove(position);
                return position;
            }
        }
        throw new IllegalStateException("Order " + order.getId() + " is not in the kitchen");
    }

        /** Finds an order on the ticket list by its id. */
    public Optional<Order> findTicket(String orderId) {
        for (Order order : activeTickets) {
            if (order.getId().equals(orderId)) {
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    public boolean hasTicket(String orderId) {
        return findTicket(orderId).isPresent();
    }

        // Subject side (Observer pattern)

    /** Subscribes an observer to every future order event. */
    public void attach(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Cannot attach a null observer");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /** Unsubscribes an observer; it hears nothing after this. */
    public void detach(OrderObserver observer) {
        observers.remove(observer);
    }

    /** Tells every attached observer what just happened to an order. */
    public void notifyObservers(Order order, OrderEvent event) {
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.update(order, event);
        }
    }

    /** Orders currently being prepared, in the order they reached the kitchen. */
    public List<Order> getActiveTickets() {
        return Collections.unmodifiableList(activeTickets);
    }
}