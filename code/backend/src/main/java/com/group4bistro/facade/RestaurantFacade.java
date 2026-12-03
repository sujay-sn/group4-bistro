package com.group4bistro.facade;

import com.group4bistro.domain.menu.MenuCategory;
import com.group4bistro.domain.menu.MenuItem;
import com.group4bistro.domain.order.Order;
import com.group4bistro.domain.payment.LegacyPosTerminal;
import com.group4bistro.domain.payment.PaymentProcessor;
import com.group4bistro.domain.payment.PaymentResult;
import com.group4bistro.domain.payment.PosTerminalAdapter;
import com.group4bistro.domain.pricing.HappyHourPricing;
import com.group4bistro.domain.pricing.PricingStrategy;
import com.group4bistro.domain.pricing.RegularPricing;
import com.group4bistro.domain.pricing.StudentDiscountPricing;
import com.group4bistro.persistence.MenuRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Facade pattern: the single entry point into the restaurant system.
 *
 * Controllers and the console demo call this class only; they never reach
 * into the menu, order, kitchen, pricing or payment packages directly.
 *
 * Planned methods (add yours here as your feature lands):
 *   Sakshi    - placeOrder(...) builds an Order with OrderBuilder and add-on decorators
 *   Ganesh    - sendToKitchen(orderId), cancelOrder(orderId), undoLastCommand()
 *   Thejashvi - getPricingStrategies() and checkout(order, pricingStrategyKey) are in;
 *               checkout(orderId, pricingStrategyKey) follows once findOrder(orderId) lands
 */
@Service
public class RestaurantFacade {

    private final MenuRepository menuRepository;
    private final Map<String, PricingStrategy> pricingStrategies = new LinkedHashMap<>();
    private final PaymentProcessor paymentProcessor;

    public RestaurantFacade(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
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
