package com.group4bistro.api;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;
import com.group4bistro.persistence.InMemoryMenuRepository;
import com.group4bistro.persistence.InMemoryOrderRepository;

/**
 * Tests for the live kitchen stream: an observer that pushes kitchen events to
 * open browser connections. A recording connection stands in for a browser.
 */
public class KitchenEventStreamTests {

    private RestaurantFacade facade;
    private KitchenEventStream stream;

    @BeforeEach
    public void setUp() {
        Kitchen.getInstance().reset();
        facade = new RestaurantFacade(new InMemoryMenuRepository(), new InMemoryOrderRepository());
        stream = new KitchenEventStream(facade);
    }

    @Test
    public void aNewConnectionGetsTheCurrentQueueFirst() {
        Order order = facade.placeOrder(5, "Alex", "", List.of(new OrderLine("M203", List.of("EXTRA_CHEESE"))));
        facade.sendToKitchen(order.getId());
        RecordingConnection browser = new RecordingConnection();

        stream.register(browser);

        KitchenStreamEvent first = browser.received.get(0);
        assertEquals("CONNECTED", first.event());
        assertEquals(order.getId(), first.orders().get(0).orderId());
    }

    @Test
    public void everyKitchenEventIsPushedWithTheQueueAfterIt() {
        RecordingConnection browser = new RecordingConnection();
        stream.register(browser);
        Order order = facade.placeOrder(3, "Kim", "", List.of(new OrderLine("M204", List.of())));

        facade.sendToKitchen(order.getId());
        facade.advanceOrder(order.getId());

        assertEquals(List.of("CONNECTED", "SENT_TO_KITCHEN", "STATUS_CHANGED"),
                browser.received.stream().map(KitchenStreamEvent::event).toList());
        KitchenStreamEvent last = browser.received.get(2);
        assertEquals("PREPARING", last.status());
        assertEquals("PREPARING", last.orders().get(0).status());
    }

    @Test
    public void everyOpenConnectionHearsTheSameEvent() {
        RecordingConnection first = new RecordingConnection();
        RecordingConnection second = new RecordingConnection();
        stream.register(first);
        stream.register(second);
        Order order = facade.placeOrder(2, "Sam", "", List.of(new OrderLine("D301", List.of())));

        facade.sendToKitchen(order.getId());

        assertEquals(2, first.received.size());
        assertEquals(2, second.received.size());
    }

    @Test
    public void aClosedConnectionIsDropped() {
        stream.register(new RecordingConnection());
        stream.register(new BrokenConnection());
        assertEquals(1, stream.getConnectionCount());

        Order order = facade.placeOrder(4, "Lee", "", List.of(new OrderLine("B402", List.of())));
        facade.sendToKitchen(order.getId());

        assertEquals(1, stream.getConnectionCount());
    }
    
        @Test
    public void shuttingDownClosesEveryConnection() {
        RecordingConnection browser = new RecordingConnection();
        stream.register(browser);

        stream.closeAllConnections();

        assertTrue(browser.closed);
        assertEquals(0, stream.getConnectionCount());
    }

    /** Stands in for a browser: keeps every event it is sent. */
    private static class RecordingConnection extends SseEmitter {

        private final List<KitchenStreamEvent> received = new ArrayList<>();
        private boolean closed;

        @Override
        public void complete() {
            closed = true;
        }

        @Override
        public void send(SseEventBuilder event) {
            for (ResponseBodyEmitter.DataWithMediaType part : event.build()) {
                if (part.getData() instanceof KitchenStreamEvent update) {
                    received.add(update);
                }
            }
        }
    }

    /** A browser that has gone away: every send fails. */
    private static class BrokenConnection extends SseEmitter {

        @Override
        public void send(SseEventBuilder event) throws IOException {
            throw new IOException("Connection closed");
        }
    }
}