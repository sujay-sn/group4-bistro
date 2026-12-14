package com.group4bistro.demo;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.group4bistro.domain.auth.AuthorizedCommand;
import com.group4bistro.domain.auth.NotAuthorizedException;
import com.group4bistro.domain.auth.StaffRole;
import com.group4bistro.domain.checkout.Receipt;
import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.payment.StripeIntent;
import com.group4bistro.domain.payment.StripePaymentAdapter;
import com.group4bistro.domain.payment.StripePaymentIntents;
import com.group4bistro.domain.pricing.PricingStrategy;
import com.group4bistro.facade.OrderLine;
import com.group4bistro.facade.RestaurantFacade;

/**
 * Console demo for pricing, payment, checkout and sign-in roles: Strategy,
 * Adapter, Template Method, and the AuthorizedCommand decorator.
 */
@Component
@org.springframework.core.annotation.Order(40)
public class PaymentPatternDemo implements PatternDemo {

    private static final List<OrderLine> SAMPLE_LINES = List.of(
            new OrderLine("M203", List.of()), new OrderLine("B401", List.of()), new OrderLine("D301", List.of()));

    private final RestaurantFacade facade;

    public PaymentPatternDemo(RestaurantFacade facade) {
        this.facade = facade;
    }

    @Override
    public String getTitle() {
        return "Pricing, payment, checkout and roles: Strategy + Adapter + Template Method + Decorator";
    }

    @Override
    public void run() {
        Order dineIn = facade.placeOrder(7, "Priya", "", SAMPLE_LINES);
        double subtotal = dineIn.getSubtotal();
        System.out.printf("Sample order %s for table %d: %s. Subtotal $%.2f.%n",
                dineIn.getId(), dineIn.getTableNumber(), describeItems(dineIn), subtotal);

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

        System.out.println("Adapter: StripePaymentAdapter puts Stripe's PaymentIntents API behind the same interface.");
        System.out.println("Here a stand-in for Stripe approves the charge, so the demo needs no network or keys.");
        StripePaymentIntents stripeStandIn = (amountInCents, currency, card, orderId, idempotencyKey) ->
                new StripeIntent("pi_demo_" + amountInCents, "succeeded", null, null);
        printPayment(new StripePaymentAdapter(stripeStandIn, "pm_card_visa").pay("ORD-DEMO", 22.60),
                "pay(\"ORD-DEMO\", 22.60)");
        System.out.printf("  Card payments through the real Stripe API are %s on this server.%n",
                facade.isCardPaymentEnabled() ? "on (test mode)" : "off (no Stripe test key set)");

        System.out.println();
        System.out.println("Template Method: checkout() is final and runs the same steps for every order type.");
        System.out.println("Only the order-type charge differs. Both orders below are the same dishes at happy hour.");
        Order takeout = facade.placeOrder(12, "Sam", "Takeout", SAMPLE_LINES);
        serve(dineIn);
        serve(takeout);
        printReceipt(facade.checkout(dineIn.getId(), "DINE_IN", "HAPPY_HOUR").orElseThrow());
        printReceipt(facade.checkout(takeout.getId(), "TAKEOUT", "HAPPY_HOUR").orElseThrow());

        System.out.println("Template Method: the first step checks the order was served, so nothing is charged before then.");
        Order notServed = facade.placeOrder(4, "Lee", "", List.of(new OrderLine("B402", List.of())));
        try {
            facade.checkout(notServed.getId(), "DINE_IN", "REGULAR");
        } catch (IllegalStateException e) {
            System.out.println("  " + e.getMessage() + ".");
        }

        System.out.println();
        System.out.println("Decorator: AuthorizedCommand wraps a kitchen command and checks the signed-in role before it runs.");
        for (StaffRole role : List.of(StaffRole.WAITER, StaffRole.CHEF)) {
            OrderCommand guarded = new AuthorizedCommand(sampleCancel(), () -> Optional.of(role),
                    EnumSet.of(StaffRole.CHEF, StaffRole.MANAGER));
            try {
                guarded.execute();
            } catch (NotAuthorizedException e) {
                System.out.printf("  %-7s refused: %s%n", role, e.getMessage());
            }
        }
    }

    /** A stand-in kitchen command, so the demo shows the decorator without touching the live kitchen. */
    private OrderCommand sampleCancel() {
        return new OrderCommand() {
            @Override
            public void execute() {
                System.out.printf("  %-7s ran:     %s%n", "CHEF", describe());
            }

            @Override
            public void undo() {
            }

            @Override
            public String describe() {
                return "Cancel order ORD-DEMO";
            }

            @Override
            public Order getOrder() {
                return null;
            }
        };
    }

    /** Sends an order to the kitchen and moves it on until it is served. */
    private void serve(Order order) {
        facade.sendToKitchen(order.getId());
        while (!"SERVED".equals(facade.findOrder(order.getId()).orElseThrow().getState().getName())) {
            facade.advanceOrder(order.getId());
        }
    }

    private String describeItems(Order order) {
        return String.join(", ", order.getItems().stream().map(OrderItem::getDescription).toList());
    }

    private void printPayment(PaymentResult result, String call) {
        System.out.printf("  %-24s success=%-5s transactionId=%-9s message=%s%n",
                call, result.success(), result.transactionId(), result.message());
    }

    private void printReceipt(Receipt receipt) {
        System.out.printf("  %-8s %s  $%.2f, after %s $%.2f, + %s $%.2f = $%.2f  %s (%s), now %s%n",
                receipt.orderType(), receipt.orderId(), receipt.subtotal(), receipt.pricingStrategy(),
                receipt.afterPricing(), receipt.chargeDescription(), receipt.orderTypeCharge(),
                receipt.amountDue(), receipt.payment().message(), receipt.payment().transactionId(),
                receipt.status());
    }
}
