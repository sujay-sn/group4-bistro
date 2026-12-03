package com.group4bistro.api;

/**
 * JSON shape for one pricing strategy: the key to send at checkout and its display name.
 */
public record PricingStrategyResponse(String key, String name) {
}
