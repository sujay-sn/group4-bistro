package com.group4bistro.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.group4bistro.facade.RestaurantFacade;

/**
 * Kitchen endpoints. Thin by design: translate HTTP to facade calls and back.
 *
 * Every endpoint returns the kitchen queue, so the caller always sees the
 * result of what it just did. POST /api/kitchen/orders/{orderId}/send follows
 * once orders can be looked up by id.
 */
@RestController
@RequestMapping("/api/kitchen")
public class KitchenController {

    private final RestaurantFacade facade;

    public KitchenController(RestaurantFacade facade) {
        this.facade = facade;
    }

    /** GET /api/kitchen/queue returns the orders being prepared. */
    @GetMapping("/queue")
    public KitchenQueueResponse getQueue() {
        return KitchenMapper.toResponse(facade.getKitchenQueue());
    }

        /**
     * POST /api/kitchen/orders/{orderId}/send sends a placed order to the kitchen.
     * Returns 404 for an unknown order and 409 if it is already in the kitchen.
     */
    @PostMapping("/orders/{orderId}/send")
    public ResponseEntity<KitchenQueueResponse> send(@PathVariable("orderId") String orderId) {
        try {
            if (!facade.sendToKitchen(orderId)) {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalStateException alreadyInKitchen) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(KitchenMapper.toResponse(facade.getKitchenQueue()));
    }

    /** POST /api/kitchen/orders/{orderId}/cancel cancels an order in the kitchen, or returns 404. */
    @PostMapping("/orders/{orderId}/cancel")
    public ResponseEntity<KitchenQueueResponse> cancel(@PathVariable("orderId") String orderId) {
        if (!facade.cancelOrder(orderId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(KitchenMapper.toResponse(facade.getKitchenQueue()));
    }

    /** POST /api/kitchen/undo undoes the most recent kitchen command, if there is one. */
    @PostMapping("/undo")
    public KitchenQueueResponse undo() {
        facade.undoLastCommand();
        return KitchenMapper.toResponse(facade.getKitchenQueue());
    }
}