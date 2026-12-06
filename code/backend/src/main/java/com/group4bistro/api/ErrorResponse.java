package com.group4bistro.api;

/**
 * JSON body for an error that needs explaining, e.g. a 409 for an order move
 * the current state does not allow.
 */
public record ErrorResponse(String error) {
}
