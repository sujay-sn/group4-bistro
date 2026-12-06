package com.group4bistro.api;

/**
 * JSON body for POST /api/auth/login: { "username": "waiter", "password": "waiter123" }.
 */
public record LoginRequest(String username, String password) {
}
