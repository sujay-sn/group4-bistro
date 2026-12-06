package com.group4bistro.domain.auth;

/**
 * Thrown when the acting staff member's role is not allowed to run a command.
 */
public class NotAuthorizedException extends RuntimeException {

    public NotAuthorizedException(String message) {
        super(message);
    }
}
