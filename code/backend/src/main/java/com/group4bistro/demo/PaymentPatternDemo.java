package com.group4bistro.demo;

import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.pricing.PricingStrategy;
import com.group4bistro.facade.CheckoutResult;
import com.group4bistro.facade.RestaurantFacade;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Console demo for pricing and payment: Strategy and Adapter. Owner: Thejashvi.
 */
@Component
@org.springframework.core.annotation.Order(40)
public class PaymentPatternDemo implements PatternDemo {

    private final RestaurantFacade facade;

    public PaymentPatternDemo(RestaurantFacade facade) {
        this.facade = facade;
    }

    @Override
    public String getTitle() {
        return "Pricing and payment: Strategy + Adapter";
    }

    @Override
    public void run() {
        Order order = new Order("ORD-DEMO", 7, "Priya",
                List.of(asOrderItem("M203"), asOrderItem("B401"), asOrderItem("D301")), "");
        double subtotal = order.getSubtotal();
        System.out.printf("Sample order %s for table %d: %s. Subtotal $%.2f.%n",
                order.getId(), order.getTableNumber(), describeItems(order), subtotal);

        System.out.println();
        System.out.println("Strategy: the same subtotal priced by each strategy, swapped at runtime without changing the order.");
        for (Map.Entry<String, PricingStrategy> entry : facade.getPricingStrategies().entrySet()) {
            PricingStrategy strategy = entry.getValue();
            System.out.printf("  %-11s %-27s $%.2f%n", entry.getKey(), strategy.getName(), strategy.apply(subtotal));
        }

        System.out.println();
        System.out.println("Adapter: the legacy POS terminal only speaks cents and status codes.");
        LegacyPosTerminal terminal = new LegacyPosTerminal();
        int status = terminal.processTransaction("ORD-DEMO", 2260);
        System.out.printf("  processTransaction(\"ORD-DEMO\", 2260) returned status %d, auth code %s from a separate call.%n",
                status, terminal.getLastAuthCode());

        System.out.println("Adapter: PosTerminalAdapter wraps the same terminal behind our PaymentProcessor interface.");
        PaymentProcessor processor = new PosTerminalAdapter(terminal);
        printPayment(processor.pay("ORD-DEMO", 22.60), "pay(\"ORD-DEMO\", 22.60)");
        printPayment(processor.pay("ORD-BIG", 750.00), "pay(\"ORD-BIG\", 750.00)");

        System.out.println();
        CheckoutResult result = facade.checkout(order, "HAPPY_HOUR");
        System.out.printf("Facade: checkout(order, \"HAPPY_HOUR\") priced $%.2f with %s to $%.2f, then paid through the adapter: %s (%s).%n",
                result.subtotal(), result.pricingStrategy(), result.amountDue(),
                result.payment().message(), result.payment().transactionId());
    }

    /** Wraps a menu dish as an order line. Stand-in until the order builder and decorators land. */
    private OrderItem asOrderItem(String menuItemId) {
        MenuItem dish = facade.findMenuItem(menuItemId).orElseThrow();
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

    private String describeItems(Order order) {
        return String.join(", ", order.getItems().stream().map(OrderItem::getDescription).toList());
    }

    private void printPayment(PaymentResult result, String call) {
        System.out.printf("  %-24s success=%-5s transactionId=%-9s message=%s%n",
                call, result.success(), result.transactionId(), result.message());
    }
}
