package com.group4bistro.api;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;

/**
 * Converts the kitchen's orders into API responses, so the domain classes
 * never need JSON annotations.
 */
public class KitchenMapper {

    private KitchenMapper() {
    }

    /** The queue as a response; sentAt looks up when each order reached the kitchen. */
    public static KitchenQueueResponse toResponse(List<Order> queue, Function<String, Optional<Instant>> sentAt) {
        List<KitchenTicketResponse> tickets = new ArrayList<>();
        for (Order order : queue) {
            tickets.add(toTicket(order, sentAt.apply(order.getId()).map(Instant::toString).orElse(null)));
        }
        return new KitchenQueueResponse(tickets);
    }

    private static KitchenTicketResponse toTicket(Order order, String sentAt) {
        List<String> items = new ArrayList<>();
        List<OrderLineResponse> lines = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            items.add(item.getDescription());
            lines.add(OrderMapper.toLine(item));
        }
        return new KitchenTicketResponse(order.getId(), order.getTableNumber(), order.getState().getName(),
                order.getState().getNextStep().orElse(null), OrderMapper.roleNames(order.getState().getAdvanceRoles()),
                order.getNotes(), sentAt, items, lines);
    }
}
