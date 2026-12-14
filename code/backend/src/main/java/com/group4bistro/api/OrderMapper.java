package com.group4bistro.api;

import com.group4bistro.domain.auth.StaffRole;
import com.group4bistro.domain.order.AddOn;
import com.group4bistro.domain.order.AddOnDecorator;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.facade.OrderLine;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Converts between the order API shapes and the facade/domain, so the
 * domain classes never need JSON annotations.
 */
public class OrderMapper {

    private OrderMapper() {
    }

    public static List<OrderLine> toOrderLines(CreateOrderRequest request) {
        List<OrderLine> lines = new ArrayList<>();
        if (request.items() != null) {
            for (OrderItemRequest item : request.items()) {
                lines.add(item == null ? null : new OrderLine(item.menuItemId(), item.addOns()));
            }
        }
        return lines;
    }

    public static OrderResponse toResponse(Order order) {
        List<OrderLineResponse> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            items.add(toLine(item));
        }
        return new OrderResponse(
                order.getId(), order.getState().getName(), order.getState().getNextStep().orElse(null),
                roleNames(order.getState().getAdvanceRoles()), order.getTableNumber(), order.getCustomerName(), order.getNotes(),
                items, roundCents(order.getSubtotal()));
    }

    public static List<AddOnResponse> toAddOnResponses(List<AddOn> addOns) {
        List<AddOnResponse> responses = new ArrayList<>();
        for (AddOn addOn : addOns) {
            responses.add(new AddOnResponse(addOn.name(), addOn.getLabel(), roundCents(addOn.getPrice())));
        }
        return responses;
    }

    /**
     * One order item as a response. Walks the decorator chain from the outside
     * in, collecting each add-on, until it reaches the plain dish underneath.
     */
    public static OrderLineResponse toLine(OrderItem item) {
        List<OrderLineResponse.AddOnLine> addOns = new ArrayList<>();
        OrderItem current = item;
        while (current instanceof AddOnDecorator addOn) {
            OrderItem wrapped = addOn.getWrapped();
            addOns.add(0, new OrderLineResponse.AddOnLine(addOn.getLabel(),
                    roundCents(addOn.getPrice() - wrapped.getPrice())));
            current = wrapped;
        }
        return new OrderLineResponse(item.getDescription(), roundCents(item.getPrice()),
                current.getDescription(), roundCents(current.getPrice()), addOns);
    }

    /** Role names in a fixed order, so the JSON does not change from call to call. */
    public static List<String> roleNames(Set<StaffRole> roles) {
        return roles.stream().map(StaffRole::name).sorted().toList();
    }

    private static double roundCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
