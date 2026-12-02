package edu.neu.csye6300.facade;

import edu.neu.csye6300.domain.menu.MenuCategory;
import edu.neu.csye6300.domain.menu.MenuItem;
import edu.neu.csye6300.persistence.MenuRepository;
import org.springframework.stereotype.Service;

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
 *   Thejashvi - checkout(orderId, pricingStrategyName) applies a PricingStrategy
 *               and pays through a PaymentProcessor
 */
@Service
public class RestaurantFacade {

    private final MenuRepository menuRepository;

    public RestaurantFacade(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    /** The whole menu as a Composite tree. */
    public MenuCategory getMenu() {
        return menuRepository.getMenu();
    }

    /** Finds a dish anywhere in the menu tree. */
    public Optional<MenuItem> findMenuItem(String itemId) {
        return menuRepository.findItemById(itemId);
    }
}
