package com.group4bistro.domain.kitchen;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.group4bistro.domain.order.Order;

/**
 * Command pattern: the invoker, and the receiver the commands act on.
 * Observer pattern: the subject that observers attach to.
 * Singleton pattern: the one kitchen the whole application shares.
 *
 * As the invoker, the kitchen takes OrderCommand objects, holds them in a
 * pending queue, runs them in arrival order, and keeps every executed command
 * on a history stack so the most recent one can be undone. It never needs to
 * know what a command actually does.
 *
 * As the receiver, it owns the list of active tickets (orders being cooked),
 * which the commands change through addTicket and removeTicket.
 *
 * A restaurant has exactly one kitchen, so there is exactly one Kitchen
 * object: the constructor is private and everyone reaches it through
 * getInstance(). The instance is created once, when the class is loaded, which
 * the JVM guarantees happens only once even with many threads. Web requests run
 * on many threads at the same time, so every method that touches the queue,
 * history, tickets or observers is synchronized.
 */
public class Kitchen {

    private static final Kitchen INSTANCE = new Kitchen();

    private final Deque<OrderCommand> pending = new ArrayDeque<>();
    private final Deque<OrderCommand> history = new ArrayDeque<>();
    private final List<Order> activeTickets = new ArrayList<>();
    private final List<OrderObserver> observers = new ArrayList<>();
    private final Map<String, Instant> sentAt = new HashMap<>();

    private Kitchen() {
    }

    /** The one kitchen shared by the whole application. */
    public static Kitchen getInstance() {
        return INSTANCE;
    }

    /**
     * Empties the queue, the history and the ticket list. Attached observers
     * stay attached. The application never calls this; tests call it so each
     * test starts with an empty kitchen, since the one shared instance would
     * otherwise carry orders over from earlier tests.
     */
    public synchronized void reset() {
        pending.clear();
        history.clear();
        activeTickets.clear();
        sentAt.clear();
    }

    // Invoker side

    /** Queues a command without running it yet. */
    public synchronized void submit(OrderCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Cannot submit a null command");
        }
        pending.addLast(command);
    }

    /** Runs every queued command in the order it arrived and records each one for undo. */
    public synchronized void runPending() {
        while (!pending.isEmpty()) {
            OrderCommand command = pending.removeFirst();
            command.execute();
            history.push(command);
        }
    }

    /** Queues a command and runs the queue straight away. */
    public synchronized void execute(OrderCommand command) {
        submit(command);
        runPending();
    }

    /** Undoes the most recently executed command, if there is one, and returns it. */
    public synchronized Optional<OrderCommand> undoLast() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        OrderCommand last = history.pop();
        last.undo();
        return Optional.of(last);
    }

    /** Commands waiting to run, oldest first. */
    public synchronized List<OrderCommand> getPendingCommands() {
        return List.copyOf(pending);
    }

    /** Executed commands, most recent first. */
    public synchronized List<OrderCommand> getHistory() {
        return List.copyOf(history);
    }

    // Receiver side

    /** Puts a newly sent order at the end of the kitchen's ticket list and notes the time it arrived. */
    public synchronized void addTicket(Order order) {
        addTicket(order, activeTickets.size());
        sentAt.put(order.getId(), Instant.now());
    }

    /**
     * Puts an order back at a given position, used when a cancel is undone. The
     * order keeps the time it first arrived, so the kitchen still sees how long
     * it has been waiting.
     */
    public synchronized void addTicket(Order order, int position) {
        if (hasTicket(order.getId())) {
            throw new IllegalStateException("Order " + order.getId() + " is already in the kitchen");
        }
        activeTickets.add(Math.min(position, activeTickets.size()), order);
        sentAt.putIfAbsent(order.getId(), Instant.now());
    }

    /**
     * Puts back a ticket that was in the kitchen before the application
     * restarted, at the end of the list, with the time it first arrived. This
     * is not a command: nothing is announced and there is nothing to undo.
     */
    public synchronized void restoreTicket(Order order, Instant arrivedAt) {
        if (hasTicket(order.getId())) {
            throw new IllegalStateException("Order " + order.getId() + " is already in the kitchen");
        }
        activeTickets.add(order);
        sentAt.put(order.getId(), arrivedAt);
    }

    /** When an order in the kitchen was sent there; empty for an order that is not in the kitchen. */
    public synchronized Optional<Instant> getSentAt(String orderId) {
        return hasTicket(orderId) ? Optional.ofNullable(sentAt.get(orderId)) : Optional.empty();
    }

    /** Takes an order off the ticket list and returns where it was, so an undo can restore it. */
    public synchronized int removeTicket(Order order) {
        for (int position = 0; position < activeTickets.size(); position++) {
            if (activeTickets.get(position).getId().equals(order.getId())) {
                activeTickets.remove(position);
                return position;
            }
        }
        throw new IllegalStateException("Order " + order.getId() + " is not in the kitchen");
    }

    /**
     * Called after an order in the kitchen moves to a new status. The ticket is
     * replaced with the updated order, a SERVED order leaves the kitchen, and
     * every observer hears STATUS_CHANGED. Orders that are not in the kitchen
     * are ignored.
     */
    public synchronized void orderStatusChanged(Order order) {
        for (int position = 0; position < activeTickets.size(); position++) {
            if (activeTickets.get(position).getId().equals(order.getId())) {
                if ("SERVED".equals(order.getState().getName())) {
                    activeTickets.remove(position);
                    sentAt.remove(order.getId());
                } else {
                    activeTickets.set(position, order);
                }
                notifyObservers(order, OrderEvent.STATUS_CHANGED);
                return;
            }
        }
    }

    /**
     * Called after a served order is paid for. The order has already left the
     * kitchen, but every observer still hears PAID, so screens showing served
     * orders can drop it.
     */
    public synchronized void orderPaid(Order order) {
        notifyObservers(order, OrderEvent.PAID);
    }

    /** Finds an order on the ticket list by its id. */
    public synchronized Optional<Order> findTicket(String orderId) {
        for (Order order : activeTickets) {
            if (order.getId().equals(orderId)) {
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    public synchronized boolean hasTicket(String orderId) {
        return findTicket(orderId).isPresent();
    }

    // Subject side (Observer pattern)

    /** Subscribes an observer to every future order event. */
    public synchronized void attach(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Cannot attach a null observer");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /** Unsubscribes an observer; it hears nothing after this. */
    public synchronized void detach(OrderObserver observer) {
        observers.remove(observer);
    }

    /** Tells every attached observer what just happened to an order. */
    public synchronized void notifyObservers(Order order, OrderEvent event) {
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.update(order, event);
        }
    }

    /** A snapshot of the orders being prepared, in the order they reached the kitchen. */
    public synchronized List<Order> getActiveTickets() {
        return List.copyOf(activeTickets);
    }
}
