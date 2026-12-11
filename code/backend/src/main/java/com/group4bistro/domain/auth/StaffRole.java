package com.group4bistro.domain.auth;

/**
 * The staff roles that can sign in. Waiters take orders and check them out,
 * chefs run the kitchen, and managers can do everything.
 */
public enum StaffRole {
    WAITER,
    CHEF,
    MANAGER
}
