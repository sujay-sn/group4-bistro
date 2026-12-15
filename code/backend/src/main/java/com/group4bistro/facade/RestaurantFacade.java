package com.group4bistro.facade;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.group4bistro.domain.auth.AuthorizedCommand;
import com.group4bistro.domain.auth.CurrentStaff;
import com.group4bistro.domain.auth.NotAuthorizedException;
import com.group4bistro.domain.auth.StaffRole;
import com.group4bistro.domain.checkout.CheckoutProcess;
import com.group4bistro.domain.checkout.DineInCheckout;
import com.group4bistro.domain.checkout.Quote;
import com.group4bistro.domain.checkout.Receipt;
import com.group4bistro.domain.checkout.TakeoutCheckout;
import com.group4bistro.domain.kitchen.CancelOrderCommand;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.kitchen.KitchenDisplay;
import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.kitchen.OrderObserver;
import com.group4bistro.domain.kitchen.SendToKitchenCommand;
import com.group4bistro.domain.kitchen.WaiterNotifier;
import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.AddOn;
import com.group4bistro.domain.order.BaseOrderItem;
import com.group4bistro.domain.order.CancelledState;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.order.OrderBuilder;
import com.group4bistro.domain.order.OrderItem;
import com.group4bistro.domain.order.OrderState;
import com.group4bistro.domain.order.PaidState;
import com.group4bistro.domain.order.PlacedState;
import com.group4bistro.domain.payment.CardPayments;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.pricing.HappyHourPricing;
import com.group4bistro.domain.pricing.PricingStrategy;
import com.group4bistro.domain.pricing.RegularPricing;
import com.group4bistro.domain.pricing.StudentDiscountPricing;
import com.group4bistro.persistence.MenuRepository;
import com.group4bistro.persistence.OrderRepository;

/**
 * Facade pattern: the single entry point into the restaurant system.
 *
 * Controllers and the console demo call this class only; they never reach
 * into the menu, order, kitchen, pricing, payment or checkout packages directly.
 */
@Service
public class RestaurantFacade {

    private static final Set<StaffRole> SEND_ROLES = EnumSet.of(StaffRole.WAITER, StaffRole.MANAGER);
    private static final Set<StaffRole> CANCEL_ROLES = EnumSet.of(StaffRole.CHEF, StaffRole.MANAGER);
    /** States in which a sent order still has a ticket in the kitchen. */
    private static final Set<String> STILL_IN_KITCHEN = Set.of("PLACED", "PREPARING", "READY");
    private static final String PAY_AT_POS = "POS";
    private static final String PAY_BY_CARD = "CARD";

    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;
    private final Kitchen kitchen;
    private final KitchenDisplay kitchenDisplay;
    private final WaiterNotifier waiterNotifier;
    private final Map<String, PricingStrategy> pricingStrategies = new LinkedHashMap<>();
    private final PaymentProcessor paymentProcessor;
    private final Map<String, Function<PaymentProcessor, CheckoutProcess>> checkoutTypes = new LinkedHashMap<>();
    private final Map<String, CheckoutProcess> checkoutProcesses = new LinkedHashMap<>();
    private final CardPayments cardPayments;
    private final CurrentStaff currentStaff;

    /** For tests and tools: every call runs with manager rights. */
    public RestaurantFacade(MenuRepository menuRepository, OrderRepository orderRepository) {
        this(menuRepository, orderRepository, () -> Optional.of(StaffRole.MANAGER));
    }

    /** Kitchen commands are checked against the signed-in staff role; checkout pays at the POS terminal only. */
    public RestaurantFacade(MenuRepository menuRepository, OrderRepository orderRepository,
            CurrentStaff currentStaff) {
        this(menuRepository, orderRepository, currentStaff, CardPayments.disabled());
    }

    /**
     * The application's constructor: kitchen commands are checked against the
     * signed-in staff role, and checkout can also take card payments through Stripe.
     */
    @Autowired
    public RestaurantFacade(MenuRepository menuRepository, OrderRepository orderRepository,
            CurrentStaff currentStaff, CardPayments cardPayments) {
        this.menuRepository = menuRepository;
        this.orderRepository = orderRepository;
        this.currentStaff = currentStaff;
        this.cardPayments = cardPayments;
        this.kitchen = Kitchen.getInstance();
        this.kitchenDisplay = new KitchenDisplay(kitchen);
        this.waiterNotifier = new WaiterNotifier();
        kitchen.attach(kitchenDisplay);
        kitchen.attach(waiterNotifier);
        pricingStrategies.put("REGULAR", new RegularPricing());
        pricingStrategies.put("HAPPY_HOUR", new HappyHourPricing());
        pricingStrategies.put("STUDENT", new StudentDiscountPricing());
        this.paymentProcessor = new PosTerminalAdapter(new LegacyPosTerminal());
        checkoutTypes.put("DINE_IN", DineInCheckout::new);
        checkoutTypes.put("TAKEOUT", TakeoutCheckout::new);
        checkoutTypes.forEach((key, type) -> checkoutProcesses.put(key, type.apply(paymentProcessor)));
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
        OrderBuilder builder = newOrderBuilder()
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

    /**
     * A new OrderBuilder (Builder) whose orders are numbered by the order
     * repository, so every order gets a number no other order has, even when
     * several copies of the app share one database.
     */
    public OrderBuilder newOrderBuilder() {
        return new OrderBuilder().numberedBy(orderRepository::nextOrderNumber);
    }

    /** Every add-on a dish can be ordered with, for the waiter screen. */
    public List<AddOn> getAddOns() {
        return List.of(AddOn.values());
    }

    /** Finds a placed order by its id, e.g. "ORD-1001". */
    public Optional<Order> findOrder(String orderId) {
        return orderRepository.findById(orderId);
    }

    /** Orders still in progress (neither PAID nor CANCELLED), oldest first. */
    public List<Order> getOpenOrders() {
        return orderRepository.findAll().stream()
                .filter(order -> !(order.getState() instanceof PaidState)
                        && !(order.getState() instanceof CancelledState))
                .toList();
    }

    /**
     * Moves an order to its next status (State pattern). The current state says
     * which staff roles may make the move: the kitchen starts cooking and marks
     * an order ready, and the waiter serves it. A placed order only moves on to
     * PREPARING once it is in the kitchen, because that step means the kitchen
     * accepted it. The order is saved again afterwards, since the repository
     * hands out a fresh copy on every read.
     *
     * @return empty if no order has that id
     * @throws com.group4bistro.domain.auth.NotAuthorizedException if the acting role may not make this move
     * @throws IllegalStateException if the current state does not allow the move
     */
    public Optional<Order> advanceOrder(String orderId) {
        Optional<Order> found = findOrder(orderId);
        if (found.isEmpty()) {
            return found;
        }
        Order order = found.get();
        requireMayAdvance(order);
        if (order.getState() instanceof PlacedState && !kitchen.hasTicket(orderId)) {
            throw new IllegalStateException(
                    "Cannot accept order " + orderId + " before it has been sent to the kitchen");
        }
        order.advance();
        orderRepository.save(order);
        kitchen.orderStatusChanged(order);
        rememberSentTime(orderId);
        return found;
    }

    /** Stores when the order reached the kitchen, or clears it once the order has left. */
    private void rememberSentTime(String orderId) {
        orderRepository.saveSentAt(orderId, kitchen.getSentAt(orderId).orElse(null));
    }

    /**
     * Throws NotAuthorizedException unless the acting role may make the order's
     * next move. A state that allows no plain advance (SERVED, PAID, CANCELLED)
     * is left to refuse the move itself, with its own clearer reason.
     */
    private void requireMayAdvance(Order order) {
        OrderState state = order.getState();
        Set<StaffRole> allowed = state.getAdvanceRoles();
        if (allowed.isEmpty()) {
            return;
        }
        Optional<StaffRole> role = currentStaff.role();
        if (role.isPresent() && allowed.contains(role.get())) {
            return;
        }
        String allowedNames = String.join(" or ", allowed.stream().map(StaffRole::name).sorted().toList());
        String who = role.map(r -> "you are signed in as " + r.name()).orElse("nobody is signed in");
        throw new NotAuthorizedException("Only " + allowedNames + " may " + state.getNextStep().orElse("advance")
                + " order " + order.getId() + "; " + who);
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

    // Kitchen: Command and Observer

    /**
     * Sends a placed order to the kitchen by its id.
     *
     * @return false if no order with that id has been placed
     * @throws IllegalStateException if the order is already in the kitchen
     */
    public boolean sendToKitchen(String orderId) {
        Optional<Order> order = findOrder(orderId);
        if (order.isEmpty()) {
            return false;
        }
        sendToKitchen(order.get());
        return true;
    }

    /**
     * Sends an order to the kitchen as a SendToKitchenCommand (Command), wrapped
     * in an AuthorizedCommand (Decorator) so only waiters and managers may do it.
     * Every attached observer hears about it (Observer).
     *
     * @throws IllegalStateException if the order is already in the kitchen
     * @throws com.group4bistro.domain.auth.NotAuthorizedException if the acting role may not send orders
     */
    public void sendToKitchen(Order order) {
        kitchen.execute(new AuthorizedCommand(new SendToKitchenCommand(kitchen, order), currentStaff, SEND_ROLES));
        rememberSentTime(order.getId());
    }

    /**
     * Cancels an order that is in the kitchen, as a CancelOrderCommand wrapped
     * in an AuthorizedCommand so only chefs and managers may do it.
     *
     * @return false if no order with that id is in the kitchen
     * @throws IllegalStateException if the order's state does not allow a cancel
     * @throws com.group4bistro.domain.auth.NotAuthorizedException if the acting role may not cancel orders
     */
    public boolean cancelOrder(String orderId) {
        Optional<Order> order = kitchen.findTicket(orderId);
        if (order.isEmpty()) {
            return false;
        }
        kitchen.execute(new AuthorizedCommand(new CancelOrderCommand(kitchen, order.get()), currentStaff, CANCEL_ROLES));
        orderRepository.save(order.get());
        rememberSentTime(orderId);
        return true;
    }

    /**
     * Undoes the most recent kitchen command and returns its description, if there
     * was one. The role is checked before the kitchen takes the command off its
     * history, so a refused undo leaves the history as it was.
     *
     * @throws com.group4bistro.domain.auth.NotAuthorizedException if the acting role may not undo that command
     * @throws IllegalStateException if that command can no longer be undone
     */
    public Optional<String> undoLastCommand() {
        List<OrderCommand> history = kitchen.getHistory();
        if (!history.isEmpty() && history.get(0) instanceof AuthorizedCommand guarded) {
            guarded.requireAllowed();
        }
        Optional<OrderCommand> undone = kitchen.undoLast();
        undone.ifPresent(command -> {
            orderRepository.save(command.getOrder());
            rememberSentTime(command.getOrder().getId());
        });
        return undone.map(OrderCommand::describe);
    }

        /**
     * Attaches one more observer to the kitchen, such as the live stream that
     * pushes kitchen events to browsers. Every kitchen event reaches it from then on.
     */
    public void attachKitchenObserver(OrderObserver observer) {
        kitchen.attach(observer);
    }

    /** When an order in the kitchen was sent there; empty for an order that is not in the kitchen. */
    public Optional<Instant> getSentAt(String orderId) {
        return kitchen.getSentAt(orderId);
    }

    /**
     * Picks up where the last run stopped, for storage that outlives a restart
     * (a database). Orders that were still in the kitchen go back on its
     * ticket list in the order they arrived, with their original times. (New
     * order numbers need nothing here: the repository hands them out.) The kitchen's
     * undo history is not kept, so after a restart there is nothing to undo.
     * Called once at startup; with fresh storage it changes nothing.
     */
    public void resumeFromStorage() {
        // Earliest sent first; the sort is stable, so orders sent in the same instant keep their order.
        orderRepository.findSentTimes().entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(sent -> findOrder(sent.getKey())
                        .filter(order -> STILL_IN_KITCHEN.contains(order.getState().getName()))
                        .filter(order -> !kitchen.hasTicket(order.getId()))
                        .ifPresent(order -> kitchen.restoreTicket(order, sent.getValue())));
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

    /** Every checkout process by order type key (DINE_IN, TAKEOUT), in display order. */
    public Map<String, CheckoutProcess> getCheckoutProcesses() {
        return Collections.unmodifiableMap(checkoutProcesses);
    }

    /** True when this server can take card payments (a Stripe test key is set). */
    public boolean isCardPaymentEnabled() {
        return cardPayments.isEnabled();
    }

    /** Checks out a served order and pays at the POS terminal. */
    public Optional<Receipt> checkout(String orderId, String orderType, String pricingStrategyKey) {
        return checkout(orderId, orderType, pricingStrategyKey, PAY_AT_POS, null);
    }

    /**
     * Checks out a served order. The order type picks the checkout process
     * (Template Method), the key picks the pricing strategy (Strategy), and the
     * payment method picks the adapter the payment goes through (Adapter): POS
     * for the legacy terminal, CARD for Stripe with the card the customer entered.
     * An approved payment moves the order to PAID, the order is saved again, and
     * the kitchen announces PAID to its observers.
     *
     * @param paymentMethod POS or CARD; POS when left out
     * @param cardPaymentMethodId the Stripe payment method id of the card, for CARD
     * @return empty if no order has that id
     * @throws IllegalArgumentException for a missing order id, an unknown order type, pricing strategy or
     *         payment method, or a card payment when cards are not set up or no card was given
     * @throws IllegalStateException if the order has not been served yet or is already paid
     */
    public Optional<Receipt> checkout(String orderId, String orderType, String pricingStrategyKey,
            String paymentMethod, String cardPaymentMethodId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        Function<PaymentProcessor, CheckoutProcess> checkoutType = lookUp(checkoutTypes, orderType, "order type");
        PricingStrategy strategy = lookUp(pricingStrategies, pricingStrategyKey, "pricing strategy");
        PaymentProcessor processor = paymentProcessorFor(paymentMethod, cardPaymentMethodId);
        Optional<Order> found = findOrder(orderId);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Order order = found.get();
        Receipt receipt = checkoutType.apply(processor).checkout(order, strategy);
        orderRepository.save(order);
        if (receipt.payment().success()) {
            kitchen.orderPaid(order);
        }
        return Optional.of(receipt);
    }

    /**
     * What a served order will cost with this order type and pricing strategy,
     * without paying: the pricing steps of the checkout template. The order
     * does not change.
     *
     * @return empty if no order has that id
     * @throws IllegalArgumentException for a missing order id, or an unknown order type or pricing strategy
     * @throws IllegalStateException if the order has not been served yet or is already paid
     */
    public Optional<Quote> quote(String orderId, String orderType, String pricingStrategyKey) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        CheckoutProcess process = lookUp(checkoutProcesses, orderType, "order type");
        PricingStrategy strategy = lookUp(pricingStrategies, pricingStrategyKey, "pricing strategy");
        return findOrder(orderId).map(order -> process.quote(order, strategy));
    }

    private PaymentProcessor paymentProcessorFor(String paymentMethod, String cardPaymentMethodId) {
        String method = paymentMethod == null || paymentMethod.isBlank()
                ? PAY_AT_POS
                : paymentMethod.trim().toUpperCase();
        if (PAY_AT_POS.equals(method)) {
            return paymentProcessor;
        }
        if (PAY_BY_CARD.equals(method)) {
            if (!cardPayments.isEnabled()) {
                throw new IllegalArgumentException("Card payments are not set up on this server");
            }
            if (cardPaymentMethodId == null || cardPaymentMethodId.isBlank()) {
                throw new IllegalArgumentException("A card is required to pay by card");
            }
            return cardPayments.forPaymentMethod(cardPaymentMethodId.trim());
        }
        throw new IllegalArgumentException("Unknown payment method: " + paymentMethod);
    }

    private static <T> T lookUp(Map<String, T> options, String key, String what) {
        T found = key == null ? null : options.get(key.trim().toUpperCase());
        if (found == null) {
            throw new IllegalArgumentException("Unknown " + what + ": " + key);
        }
        return found;
    }
}
