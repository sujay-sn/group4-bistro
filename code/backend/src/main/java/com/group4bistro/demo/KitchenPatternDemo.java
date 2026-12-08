package com.group4bistro.demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.order.Order;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;

/**
 * Console demo for the kitchen: Command, Observer and Singleton, working with
 * real orders placed through the facade and their states.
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
        return "Kitchen: Command + Observer + Singleton";
    }

    @Override
    public void run() {
        System.out.println("Singleton: there is one kitchen. Kitchen.getInstance() returns the same object every time: "
                + (Kitchen.getInstance() == Kitchen.getInstance()) + ".");
        System.out.println("Singleton: its constructor is private, so new Kitchen() does not compile anywhere else.");

        Order burger = facade.placeOrder(5, "Demo guest", "", List.of(
                new OrderLine("M203", List.of("EXTRA_CHEESE")), new OrderLine("B401", List.of())));
        Order salmon = facade.placeOrder(3, "Demo guest", "", List.of(new OrderLine("M204", List.of())));
        Order soup = facade.placeOrder(8, "Demo guest", "", List.of(
                new OrderLine("S103", List.of()), new OrderLine("D301", List.of())));

        System.out.println();
        System.out.println("Command: each request is an object the kitchen queues, runs, and can undo.");
        facade.sendToKitchen(burger.getId());
        facade.sendToKitchen(salmon.getId());
        facade.sendToKitchen(soup.getId());
        System.out.println("  Sent three orders. Kitchen queue: " + queue());

        facade.advanceOrder(salmon.getId());
        System.out.println("  The kitchen accepted " + salmon.getId() + ": " + queue());

        facade.cancelOrder(salmon.getId());
        System.out.println("  Cancelled " + salmon.getId() + ". The order's state allowed it and it is now "
                + statusOf(salmon) + ". Kitchen queue: " + queue());

        facade.undoLastCommand().ifPresent(undone -> System.out.println("  Undid \"" + undone + "\". "
                + salmon.getId() + " is back in its old spot and " + statusOf(salmon) + " again: " + queue()));

        facade.undoLastCommand().ifPresent(undone -> System.out.println("  Undid \"" + undone + "\". Kitchen queue: "
                + queue()));

        try {
            facade.undoLastCommand();
        } catch (IllegalStateException e) {
            System.out.println("  The next undo is refused: " + e.getMessage() + ".");
        }

        try {
            facade.sendToKitchen(burger.getId());
        } catch (IllegalStateException e) {
            System.out.println("  Sending " + burger.getId() + " again is refused: " + e.getMessage() + ".");
        }

        System.out.println();
        System.out.println("Observer: the kitchen announced every change; the observers reacted without the kitchen knowing who they are.");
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

    private List<String> queue() {
        List<String> tickets = new ArrayList<>();
        for (Order order : facade.getKitchenQueue()) {
            tickets.add(order.getId() + " " + order.getState().getName());
        }
        return tickets;
    }

    private String statusOf(Order order) {
        return facade.findOrder(order.getId()).orElseThrow().getState().getName();
    }
}