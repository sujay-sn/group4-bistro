package edu.neu.csye6300.api;

import edu.neu.csye6300.facade.RestaurantFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Menu endpoints. Thin by design: translate HTTP to facade calls and back.
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final RestaurantFacade facade;

    public MenuController(RestaurantFacade facade) {
        this.facade = facade;
    }

    /** GET /api/menu returns the full menu tree. */
    @GetMapping
    public MenuNodeResponse getMenu() {
        return MenuMapper.toResponse(facade.getMenu());
    }

    /** GET /api/menu/items/{itemId} returns one dish, or 404 if it does not exist. */
    @GetMapping("/items/{itemId}")
    public ResponseEntity<MenuNodeResponse> getItem(@PathVariable("itemId") String itemId) {
        return facade.findMenuItem(itemId)
                .map(item -> ResponseEntity.ok(MenuMapper.toResponse(item)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}