package com.group4bistro.facade;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.group4bistro.domain.kitchen.CancelOrderCommand;
import com.group4bistro.domain.kitchen.Kitchen;
import com.group4bistro.domain.kitchen.KitchenDisplay;
import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.kitchen.SendToKitchenCommand;
import com.group4bistro.domain.kitchen.WaiterNotifier;
import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.persistence.MenuRepository;

/**
 * Facade pattern: the single entry point into the restaurant system.
 *
 * Controllers and the console demo call this class only; they never reach
 * into the menu, order, kitchen, pricing or payment packages directly.
 *
 * Planned methods (add yours here as your feature lands):
 *   Sakshi    - placeOrder(...) builds an Order with OrderBuilder and add-on decorators
 *   Ganesh    - sendToKitchen(orderId), cancelOrder(orderId), undoLastCommand()
 *   Thejashvi - checkout(orderId, pricingStrategyName) applies a PricingStrategy
 *               and pays through a PaymentProcessor
 */
@Service
public class RestaurantFacade {

    private final MenuRepository menuRepository;
    private final Kitchen kitchen;
    private final KitchenDisplay kitchenDisplay;
    private final WaiterNotifier waiterNotifier;

    public RestaurantFacade(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
        this.kitchen = new Kitchen();
        this.kitchenDisplay = new KitchenDisplay(kitchen);
        this.waiterNotifier = new WaiterNotifier();
        kitchen.attach(kitchenDisplay);
        kitchen.attach(waiterNotifier);
    }

    /** The whole menu as a Composite tree. */
    public MenuCategory getMenu() {
        return menuRepository.getMenu();
    }

    /** Finds a dish anywhere in the menu tree. */
    public Optional<MenuItem> findMenuItem(String itemId) {
        return menuRepository.findItemById(itemId);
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
}

