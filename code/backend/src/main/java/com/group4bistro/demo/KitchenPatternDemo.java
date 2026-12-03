package com.group4bistro.demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.facade.RestaurantFacade;

/**
 * Console demo for the kitchen: Command and Observer. Owner: Ganesh.
 */
@Component
@org.springframework.core.annotation.Order(30)
public class KitchenPatternDemo implements PatternDemo {

    private final RestaurantFacade facade;

    public KitchenPatternDemo(RestaurantFacade facade) {
        this.facade = facade;
    }

    @Override
    public String getTitle() {
        return "Kitchen: Command + Observer";
    }

    @Override
    public void run() {
        Order burger = sampleOrder("ORD-K1", 5, "M203", "B401");
        Order salmon = sampleOrder("ORD-K2", 3, "M204");
        Order soup = sampleOrder("ORD-K3", 8, "S103", "D301");

        System.out.println("Command: each request is an object the kitchen queues, runs, and can undo.");
        facade.sendToKitchen(burger);
        facade.sendToKitchen(salmon);
        facade.sendToKitchen(soup);
        System.out.println("  Sent three orders. Kitchen queue: " + queueIds());

        facade.cancelOrder("ORD-K2");
        System.out.println("  Cancelled ORD-K2. Kitchen queue: " + queueIds());

        facade.undoLastCommand().ifPresent(undone ->
                System.out.println("  Undid \"" + undone + "\". ORD-K2 is back in its old spot: " + queueIds()));

        facade.undoLastCommand().ifPresent(undone ->
                System.out.println("  Undid \"" + undone + "\". Kitchen queue: " + queueIds()));

        try {
            facade.sendToKitchen(burger);
        } catch (IllegalStateException e) {
            System.out.println("  Sending ORD-K1 again is refused: " + e.getMessage() + ".");
        }

        System.out.println();
        System.out.println("Observer: the kitchen announced every change; two observers reacted without the kitchen knowing who they are.");
        for (String line : facade.getKitchenDisplayLog()) {
            System.out.println("  " + line);
        }
        System.out.println();
        for (String line : facade.getWaiterMessages()) {
            System.out.println("  " + line);
        }

        System.out.println();
        System.out.println("Observer: the display redrew itself after every event and now shows:");
        for (String line : facade.getKitchenScreen()) {
            System.out.println("  " + line);
        }
    }

    private List<String> queueIds() {
        List<String> ids = new ArrayList<>();
        for (Order order : facade.getKitchenQueue()) {
            ids.add(order.getId());
        }
        return ids;
    }

    /** Builds an order straight from menu dishes. Stand-in until the order builder lands. */
    private Order sampleOrder(String orderId, int table, String... menuItemIds) {
        List<OrderItem> items = new ArrayList<>();
        for (String menuItemId : menuItemIds) {
            items.add(asOrderItem(facade.findMenuItem(menuItemId).orElseThrow()));
        }
        return new Order(orderId, table, "Demo guest", items, "");
    }

    private OrderItem asOrderItem(MenuItem dish) {
        return new OrderItem() {
            @Override
            public String getDescription() {
                return dish.getName();
            }

            @Override
            public double getPrice() {
                return dish.getPrice();
            }
        };
    }
}