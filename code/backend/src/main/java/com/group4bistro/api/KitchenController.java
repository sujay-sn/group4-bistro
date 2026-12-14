package com.group4bistro.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.group4bistro.facade.RestaurantFacade;

/**
 * Kitchen endpoints. Thin by design: translate HTTP to facade calls and back.
 *
 * Every endpoint returns the kitchen queue, so the caller always sees the
 * result of what it just did.
 */
@RestController
@RequestMapping("/api/kitchen")
public class KitchenController {

    private final RestaurantFacade facade;
    private final KitchenEventStream eventStream;

    public KitchenController(RestaurantFacade facade, KitchenEventStream eventStream) {
        this.facade = facade;
        this.eventStream = eventStream;
    }

    /**
     * GET /api/kitchen/stream keeps the response open and pushes a "kitchen"
     * event for every change in the kitchen (Server-Sent Events). The first
     * event, CONNECTED, carries the current queue.
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return eventStream.subscribe();
    }

    /** GET /api/kitchen/queue returns the orders in the kitchen as one snapshot. */
    @GetMapping("/queue")
    public KitchenQueueResponse getQueue() {
        return KitchenMapper.toResponse(facade.getKitchenQueue(), facade::getSentAt);
    }

    /**
     * POST /api/kitchen/orders/{orderId}/send sends a placed order to the kitchen.
     * Returns 404 for an unknown order, and 409 with a reason if it is already
     * in the kitchen or is no longer PLACED.
     */
    @PostMapping("/orders/{orderId}/send")
    public ResponseEntity<?> send(@PathVariable("orderId") String orderId) {
        try {
            if (!facade.sendToKitchen(orderId)) {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalStateException refused) {
            return conflict(refused);
        }
        return ResponseEntity.ok(KitchenMapper.toResponse(facade.getKitchenQueue(), facade::getSentAt));
    }

    /**
     * POST /api/kitchen/orders/{orderId}/cancel cancels an order in the kitchen.
     * Returns 404 if it isn't in the kitchen, and 409 with a reason if its state
     * does not allow a cancel.
     */
    @PostMapping("/orders/{orderId}/cancel")
    public ResponseEntity<?> cancel(@PathVariable("orderId") String orderId) {
        try {
            if (!facade.cancelOrder(orderId)) {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalStateException refused) {
            return conflict(refused);
        }
        return ResponseEntity.ok(KitchenMapper.toResponse(facade.getKitchenQueue(), facade::getSentAt));
    }

    /**
     * POST /api/kitchen/undo undoes the most recent kitchen command, if there is
     * one. Returns 409 with a reason if that command can no longer be undone.
     */
    @PostMapping("/undo")
    public ResponseEntity<?> undo() {
        try {
            facade.undoLastCommand();
        } catch (IllegalStateException refused) {
            return conflict(refused);
        }
        return ResponseEntity.ok(KitchenMapper.toResponse(facade.getKitchenQueue(), facade::getSentAt));
    }

    private static ResponseEntity<ErrorResponse> conflict(IllegalStateException refused) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(refused.getMessage()));
    }
}