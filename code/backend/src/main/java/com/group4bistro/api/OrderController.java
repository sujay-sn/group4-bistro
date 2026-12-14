package com.group4bistro.api;

import com.group4bistro.domain.order.Order;
import com.group4bistro.facade.RestaurantFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Order endpoints. Thin by design: translate HTTP to facade calls and back.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final RestaurantFacade facade;

    public OrderController(RestaurantFacade facade) {
        this.facade = facade;
    }

    /** POST /api/orders places an order; 201 with the order, or 400 for bad input. */
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody CreateOrderRequest request) {
        try {
            Order order = facade.placeOrder(request.tableNumber(), request.customerName(),
                    request.notes(), OrderMapper.toOrderLines(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.toResponse(order));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /** GET /api/orders lists the orders still in progress (not PAID or CANCELLED), oldest first. */
    @GetMapping
    public List<OrderResponse> getOpenOrders() {
        return facade.getOpenOrders().stream().map(OrderMapper::toResponse).toList();
    }

    /** GET /api/orders/add-ons lists the add-ons with their codes and prices. */
    @GetMapping("/add-ons")
    public List<AddOnResponse> getAddOns() {
        return OrderMapper.toAddOnResponses(facade.getAddOns());
    }

    /** GET /api/orders/{orderId} returns one order, or 404 if it does not exist. */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable("orderId") String orderId) {
        return facade.findOrder(orderId)
                .map(order -> ResponseEntity.ok(OrderMapper.toResponse(order)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /api/orders/{orderId}/advance moves an order to its next status.
     * Returns the order, 404 for an unknown id, 403 with an error message when
     * the signed-in role may not make this move (see ApiExceptionHandler), or
     * 409 with an error message when the current state does not allow it.
     */
    @PostMapping("/{orderId}/advance")
    public ResponseEntity<?> advanceOrder(@PathVariable("orderId") String orderId) {
        try {
            return facade.advanceOrder(orderId)
                    .<ResponseEntity<?>>map(order -> ResponseEntity.ok(OrderMapper.toResponse(order)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }
}
