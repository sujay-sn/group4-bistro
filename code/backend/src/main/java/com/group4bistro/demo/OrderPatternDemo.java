package com.group4bistro.demo;

import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.ExtraCheese;
import com.group4bistro.domain.order.ExtraSpicy;
import com.group4bistro.domain.order.MakeItCombo;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.order.OrderState;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Console demo for the order subsystem: Decorator, Builder and State.
 *
 * Spring's @Order is written in full because the domain class Order has the same name.
 */
@Component
@org.springframework.core.annotation.Order(20)
public class OrderPatternDemo implements PatternDemo {

    private final RestaurantFacade facade;

    public OrderPatternDemo(RestaurantFacade facade) {
        this.facade = facade;
    }

    @Override
    public String getTitle() {
        return "Orders: Decorator + Builder + State";
    }

    @Override
    public void run() {
        MenuItem burger = facade.findMenuItem("M203").orElseThrow();
        MenuItem wings = facade.findMenuItem("S102").orElseThrow();
        MenuItem lemonade = facade.findMenuItem("B401").orElseThrow();

        System.out.println("Decorator: each add-on wraps the item before it, adding to the description and price.");
        OrderItem item = new BaseOrderItem(burger);
        printItem("plain dish", item);
        item = new ExtraCheese(item);
        printItem("wrapped in ExtraCheese", item);
        item = new MakeItCombo(item);
        printItem("wrapped in MakeItCombo", item);
        System.out.println("Decorator: the same add-ons stack on any dish, with no subclass per combination.");
        printItem("wings, double spicy", new ExtraSpicy(new ExtraSpicy(new BaseOrderItem(wings))));

        System.out.println();
        System.out.println("Builder: an order is assembled step by step, then validated in build().");
        Order built = facade.newOrderBuilder()
                .forTable(7)
                .customer("Jordan")
                .addItem(item)
                .addItem(new BaseOrderItem(lemonade))
                .notes("Birthday, bring a candle")
                .build();
        printOrder(built);

        try {
            facade.newOrderBuilder().forTable(3).customer("Sam").build();
        } catch (IllegalArgumentException e) {
            System.out.println("Builder: build() rejects an order with no items. " + e.getMessage() + ".");
        }
        try {
            facade.newOrderBuilder().addItem(new BaseOrderItem(lemonade)).build();
        } catch (IllegalArgumentException e) {
            System.out.println("Builder: build() rejects a missing table. " + e.getMessage() + ".");
        }

        System.out.println();
        System.out.println("Facade: placeOrder() looks up the dishes, applies add-on codes as decorators and builds the order.");
        Order placed = facade.placeOrder(5, "Alex", "No onions", List.of(
                new OrderLine("M203", List.of("EXTRA_CHEESE", "MAKE_IT_COMBO")),
                new OrderLine("B401", List.of())));
        printOrder(placed);
        System.out.println("Facade: findOrder(\"" + placed.getId() + "\") returns it from the order repository: "
                + facade.findOrder(placed.getId()).isPresent() + ".");

        System.out.println();
        System.out.println("State: each status is its own class, and Order hands advance(), cancel() and pay() to it.");
        System.out.println("State: each state also names its next move and the staff roles allowed to make it.");
        System.out.println("  " + built.getId() + " starts as " + built.getState().getName());
        for (int move = 0; move < 3; move++) {
            OrderState before = built.getState();
            built.advance();
            System.out.printf("  advance(): %-10s -> %-10s (decided by %s; %s may %s)%n",
                    before.getName(), built.getState().getName(), before.getClass().getSimpleName(),
                    String.join(" or ", before.getAdvanceRoles().stream().map(Enum::name).sorted().toList()),
                    before.getNextStep().orElse("advance"));
        }
        try {
            built.advance();
        } catch (IllegalStateException e) {
            System.out.println("State: ServedState refuses a plain advance. " + e.getMessage() + ".");
        }
        OrderState beforePay = built.getState();
        built.pay();
        System.out.printf("  pay():     %-10s -> %-10s (checkout calls this once the payment is approved)%n",
                beforePay.getName(), built.getState().getName());
        try {
            built.advance();
        } catch (IllegalStateException e) {
            System.out.println("State: PaidState refuses to move on. " + e.getMessage() + ".");
        }

        Order cancelled = facade.newOrderBuilder().forTable(2).customer("Kim").addItem(new BaseOrderItem(lemonade)).build();
        cancelled.advance();
        OrderState saved = cancelled.getState();
        cancelled.cancel();
        System.out.println("State: " + cancelled.getId() + " is cancelled while " + saved.getName()
                + "; it is now " + cancelled.getState().getName() + ".");
        try {
            cancelled.advance();
        } catch (IllegalStateException e) {
            System.out.println("State: CancelledState refuses to move on. " + e.getMessage() + ".");
        }
        cancelled.restoreState(saved);
        System.out.println("State: restoreState() puts back the saved state, as undoing a kitchen cancel needs: "
                + cancelled.getState().getName() + ".");
    }

    private void printItem(String label, OrderItem item) {
        System.out.printf("  %-24s %-45s $%6.2f%n", label, item.getDescription(), item.getPrice());
    }

    private void printOrder(Order order) {
        System.out.printf("  %s  table %d  %s  (notes: %s)%n",
                order.getId(), order.getTableNumber(), order.getCustomerName(), order.getNotes());
        for (OrderItem line : order.getItems()) {
            System.out.printf("    %-45s $%6.2f%n", line.getDescription(), line.getPrice());
        }
        System.out.printf("    %-45s $%6.2f%n", "Subtotal", order.getSubtotal());
    }
}
