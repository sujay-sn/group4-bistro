package com.group4bistro.facade;

import com.group4bistro.domain.kitchen.CancelOrderCommand;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.kitchen.KitchenDisplay;
import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.kitchen.SendToKitchenCommand;
import com.group4bistro.domain.kitchen.WaiterNotifier;
import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.AddOn;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.pricing.HappyHourPricing;
import com.group4bistro.domain.pricing.PricingStrategy;
import com.group4bistro.domain.pricing.RegularPricing;
import com.group4bistro.domain.pricing.StudentDiscountPricing;
import com.group4bistro.persistence.MenuRepository;
import com.group4bistro.persistence.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Facade pattern: the single entry point into the restaurant system.
 *
 * Controllers and the console demo call this class only; they never reach
 * into the menu, order, kitchen, pricing or payment packages directly.
 *
 * Planned methods (add yours here as your feature lands):
 *   Ganesh    - sendToKitchen(orderId), cancelOrder(orderId), undoLastCommand()
 *   Thejashvi - getPricingStrategies() and checkout(order, pricingStrategyKey) are in;
 *               checkout(orderId, pricingStrategyKey) follows once findOrder(orderId) lands
 */
@Service
public class RestaurantFacade {

    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;
    private final Kitchen kitchen;
    private final KitchenDisplay kitchenDisplay;
    private final WaiterNotifier waiterNotifier;
    private final Map<String, PricingStrategy> pricingStrategies = new LinkedHashMap<>();
    private final PaymentProcessor paymentProcessor;

    public RestaurantFacade(MenuRepository menuRepository, OrderRepository orderRepository) {
        this.menuRepository = menuRepository;
        this.orderRepository = orderRepository;
        this.kitchen = new Kitchen();
        this.kitchenDisplay = new KitchenDisplay(kitchen);
        this.waiterNotifier = new WaiterNotifier();
        kitchen.attach(kitchenDisplay);
        kitchen.attach(waiterNotifier);
        pricingStrategies.put("REGULAR", new RegularPricing());
        pricingStrategies.put("HAPPY_HOUR", new HappyHourPricing());
        pricingStrategies.put("STUDENT", new StudentDiscountPricing());
        this.paymentProcessor = new PosTerminalAdapter(new LegacyPosTerminal());
    }

    /** The whole menu as a Composite tree. */
    public MenuCategory getMenu() {
        return menuRepository.getMenu();
    }

    /** Finds a dish anywhere in the menu tree. */
    public Optional<MenuItem> findMenuItem(String itemId) {
        return menuRepository.findItemById(itemId);
    }

    /**
     * Places a new order. Each line's menu item is looked up, wrapped as a
     * BaseOrderItem, and decorated with its add-ons (Decorator); the lines are
     * then assembled into an Order by the OrderBuilder (Builder) and stored.
     *
     * @throws IllegalArgumentException for an unknown menu item or add-on code,
     *         a table number below 1, or an order with no items
     */
    public Order placeOrder(int tableNumber, String customerName, String notes, List<OrderLine> lines) {
        OrderBuilder builder = new OrderBuilder()
                .forTable(tableNumber)
                .customer(customerName)
                .notes(notes);
        if (lines != null) {
            for (OrderLine line : lines) {
                builder.addItem(toOrderItem(line));
            }
        }
        return orderRepository.save(builder.build());
    }

    /** Finds a placed order by its id, e.g. "ORD-1001". */
    public Optional<Order> findOrder(String orderId) {
        return orderRepository.findById(orderId);
    }

    private OrderItem toOrderItem(OrderLine line) {
        if (line == null) {
            throw new IllegalArgumentException("Order line is missing");
        }
        MenuItem menuItem = findMenuItem(line.menuItemId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown menu item: " + line.menuItemId()));
        OrderItem item = new BaseOrderItem(menuItem);
        if (line.addOns() != null) {
            for (String code : line.addOns()) {
                item = AddOn.fromCode(code).applyTo(item);
            }
        }
        return item;
    }

    // Kitchen (Ganesh): Command and Observer

    /**
     * Sends an order to the kitchen as a SendToKitchenCommand (Command).
     * Every attached observer hears about it (Observer).
     *
     * Takes the Order itself until the order repository is in place; then a
     * sendToKitchen(orderId) overload looks the order up and calls this.
     *
     * @throws IllegalStateException if the order is already in the kitchen
     */
    public void sendToKitchen(Order order) {
        kitchen.execute(new SendToKitchenCommand(kitchen, order));
    }

    /**
     * Cancels an order that is in the kitchen, as a CancelOrderCommand.
     *
     * @return false if no order with that id is in the kitchen
     */
    public boolean cancelOrder(String orderId) {
        Optional<Order> order = kitchen.findTicket(orderId);
        if (order.isEmpty()) {
            return false;
        }
        kitchen.execute(new CancelOrderCommand(kitchen, order.get()));
        return true;
    }

    /** Undoes the most recent kitchen command and returns its description, if there was one. */
    public Optional<String> undoLastCommand() {
        return kitchen.undoLast().map(OrderCommand::describe);
    }

    /** Orders being prepared, in the order they reached the kitchen. */
    public List<Order> getKitchenQueue() {
        return kitchen.getActiveTickets();
    }

    /** What the kitchen display screen shows right now. */
    public List<String> getKitchenScreen() {
        return kitchenDisplay.getScreen();
    }

    /** Every change the kitchen display has reacted to, oldest first. */
    public List<String> getKitchenDisplayLog() {
        return kitchenDisplay.getLog();
    }

    /** Every message sent to the waiter, oldest first. */
    public List<String> getWaiterMessages() {
        return waiterNotifier.getMessages();
    }

    /** Every pricing strategy by key (REGULAR, HAPPY_HOUR, STUDENT), in display order. */
    public Map<String, PricingStrategy> getPricingStrategies() {
        return Collections.unmodifiableMap(pricingStrategies);
    }

    /**
     * Prices the order with the chosen strategy (Strategy) and charges the
     * result through the POS terminal (Adapter).
     *
     * Takes the Order itself until the order repository is in place; then a
     * checkout(orderId, pricingStrategyKey) overload looks the order up and calls this.
     *
     * @throws IllegalArgumentException if the strategy key is unknown
     */
    public CheckoutResult checkout(Order order, String pricingStrategyKey) {
        PricingStrategy strategy = pricingStrategyKey == null
                ? null
                : pricingStrategies.get(pricingStrategyKey.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown pricing strategy: " + pricingStrategyKey);
        }
        double subtotal = order.getSubtotal();
        double amountDue = strategy.apply(subtotal);
        PaymentResult payment = paymentProcessor.pay(order.getId(), amountDue);
        return new CheckoutResult(order.getId(), subtotal, strategy.getName(), amountDue, payment);
    }
}
