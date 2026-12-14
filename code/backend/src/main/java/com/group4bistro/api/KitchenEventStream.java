package com.group4bistro.api;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.group4bistro.domain.kitchen.OrderEvent;
import com.group4bistro.domain.kitchen.OrderObserver;
import com.group4bistro.domain.order.Order;
import com.group4bistro.facade.RestaurantFacade;

/**
 * Observer pattern: a concrete observer that pushes every kitchen event to the
 * browsers watching the kitchen, using Server-Sent Events.
 *
 * Each open kitchen page holds one SseEmitter, an HTTP response that stays
 * open. When the kitchen announces an event, this observer writes it to every
 * open connection, and the page redraws on its own. The kitchen does not know
 * browsers exist: to the kitchen this is just one more OrderObserver, next to
 * the kitchen display and the waiter notifier. It lives in api/ because it
 * uses Spring's SseEmitter, which the domain must not import.
 */
@Component
public class KitchenEventStream implements OrderObserver {

    private static final long CONNECTION_TIMEOUT_MS = Duration.ofMinutes(30).toMillis();

    private final RestaurantFacade facade;
    private final List<SseEmitter> connections = new CopyOnWriteArrayList<>();

    public KitchenEventStream(RestaurantFacade facade) {
        this.facade = facade;
        facade.attachKitchenObserver(this);
    }

    /** Opens a new live connection and sends it the current queue straight away. */
    public SseEmitter subscribe() {
        SseEmitter connection = new SseEmitter(CONNECTION_TIMEOUT_MS);
        register(connection);
        return connection;
    }

    /**
     * Starts sending kitchen events to a connection, beginning with the current
     * queue. A connection that closes, times out or fails is dropped.
     */
    public void register(SseEmitter connection) {
        connections.add(connection);
        connection.onCompletion(() -> connections.remove(connection));
        connection.onTimeout(() -> connections.remove(connection));
        connection.onError(error -> connections.remove(connection));
        send(connection, new KitchenStreamEvent("CONNECTED", null, null, null, currentQueue()));
    }

    @Override
    public void update(Order order, OrderEvent event) {
        KitchenStreamEvent update = new KitchenStreamEvent(event.name(), order.getId(),
                order.getTableNumber(), order.getState().getName(), currentQueue());
        for (SseEmitter connection : connections) {
            send(connection, update);
        }
    }

    /**
     * Closes every live connection as soon as the application starts shutting
     * down. A live connection is a request that never finishes on its own, so
     * without this the shutdown would wait for it until it times out.
     */
    @EventListener(ContextClosedEvent.class)
    public void closeAllConnections() {
        for (SseEmitter connection : connections) {
            connection.complete();
        }
        connections.clear();
    }

    /** How many browsers are watching right now. */
    public int getConnectionCount() {
        return connections.size();
    }

    private List<KitchenTicketResponse> currentQueue() {
        return KitchenMapper.toResponse(facade.getKitchenQueue(), facade::getSentAt).orders();
    }

    private void send(SseEmitter connection, KitchenStreamEvent update) {
        try {
            connection.send(SseEmitter.event().name("kitchen").data(update));
        } catch (IOException | IllegalStateException closed) {
            connections.remove(connection);
        }
    }
}