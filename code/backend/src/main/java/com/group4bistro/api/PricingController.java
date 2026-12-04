package com.group4bistro.api;

import com.group4bistro.facade.RestaurantFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Pricing endpoints. Thin by design: translate HTTP to facade calls and back.
 */
@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final RestaurantFacade facade;

    public PricingController(RestaurantFacade facade) {
        this.facade = facade;
    }

    /** GET /api/pricing/strategies lists every pricing strategy a waiter can pick at checkout. */
    @GetMapping("/strategies")
    public List<PricingStrategyResponse> getStrategies() {
        return facade.getPricingStrategies().entrySet().stream()
                .map(entry -> new PricingStrategyResponse(entry.getKey(), entry.getValue().getName()))
                .toList();
    }
}
