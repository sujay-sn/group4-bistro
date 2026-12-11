package com.group4bistro.persistence.jpa;

import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.AddOn;
import com.group4bistro.domain.order.AddOnDecorator;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.order.OrderStates;
import com.group4bistro.persistence.MenuRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts between orders and their database rows.
 *
 * Saving unwraps each decorated order item down to its BaseOrderItem and
 * records the menu item id plus the add-on codes, innermost first. Loading
 * looks the dish up in the menu and wraps it in the same decorators again,
 * in the same order, so descriptions and prices come out identical. The
 * stored status is turned back into the matching state object.
 */
public class OrderEntityMapper {

    /** Which add-on code each decorator class stands for, worked out from AddOn itself. */
    private final Map<Class<?>, AddOn> addOnByDecorator = new HashMap<>();

    public OrderEntityMapper() {
        OrderItem probe = new OrderItem() {
            @Override
            public String getDescription() {
                return "";
            }

            @Override
            public double getPrice() {
                return 0;
            }
        };
        for (AddOn addOn : AddOn.values()) {
            addOnByDecorator.put(addOn.applyTo(probe).getClass(), addOn);
        }
    }

    /** One row per order item. */
    public List<OrderLineEntity> toLines(Order order) {
        List<OrderLineEntity> lines = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            lines.add(toLine(item));
        }
        return lines;
    }

    private OrderLineEntity toLine(OrderItem item) {
        Deque<String> codes = new ArrayDeque<>();
        OrderItem current = item;
        while (current instanceof AddOnDecorator decorator) {
            AddOn addOn = addOnByDecorator.get(decorator.getClass());
            if (addOn == null) {
                throw new IllegalArgumentException("No add-on code for " + decorator.getClass().getSimpleName());
            }
            codes.push(addOn.name());
            current = decorator.getWrapped();
        }
        if (!(current instanceof BaseOrderItem base)) {
            throw new IllegalArgumentException("Cannot store order item of type " + current.getClass().getSimpleName());
        }
        return new OrderLineEntity(base.getMenuItem().getId(), String.join(",", codes));
    }

    /** Rebuilds the order, re-applying each line's add-on decorators in their original order and its saved state. */
    public Order toDomain(OrderEntity row, MenuRepository menu) {
        List<OrderItem> items = new ArrayList<>();
        for (OrderLineEntity line : row.getLines()) {
            MenuItem menuItem = menu.findItemById(line.getMenuItemId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Stored order " + row.getId() + " refers to unknown menu item " + line.getMenuItemId()));
            OrderItem item = new BaseOrderItem(menuItem);
            if (!line.getAddOnCodes().isEmpty()) {
                for (String code : line.getAddOnCodes().split(",")) {
                    item = AddOn.fromCode(code).applyTo(item);
                }
            }
            items.add(item);
        }
        Order order = new Order(row.getId(), row.getTableNumber(), row.getCustomerName(), items, row.getNotes());
        order.restoreState(OrderStates.fromName(row.getStatus()));
        return order;
    }
}
