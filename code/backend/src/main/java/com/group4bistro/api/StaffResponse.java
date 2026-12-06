package com.group4bistro.api;

/**
 * JSON shape for the signed-in staff member: { "username": "waiter", "role": "WAITER" }.
 */
public record StaffResponse(String username, String role) {
}
