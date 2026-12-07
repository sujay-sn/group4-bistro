package com.group4bistro.api;

import java.util.ArrayList;
import java.util.List;

import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;

/**
 * Converts the kitchen's orders into API responses, so the domain classes
 * never need JSON annotations.
 */
public class KitchenMapper {

    private KitchenMapper() {
    }

    public static KitchenQueueResponse toResponse(List<Order> queue) {
        List<KitchenTicketResponse> tickets = new ArrayList<>();
        for (Order order : queue) {
            tickets.add(toTicket(order));
        }
        return new KitchenQueueResponse(tickets);
    }

    private static KitchenTicketResponse toTicket(Order order) {
        List<String> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            items.add(item.getDescription());
        }
        return new KitchenTicketResponse(order.getId(), order.getTableNumber(), order.getState().getName(), items);
    }
}