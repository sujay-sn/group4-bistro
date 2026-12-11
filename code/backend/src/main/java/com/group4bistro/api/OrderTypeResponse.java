package com.group4bistro.api;

/**
 * JSON shape for one order type at checkout: the key to send, its display
 * name, and what its extra charge is for.
 */
public record OrderTypeResponse(String key, String name, String chargeDescription) {
}
