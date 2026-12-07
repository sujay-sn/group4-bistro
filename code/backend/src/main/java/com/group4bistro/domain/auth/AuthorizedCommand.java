package com.group4bistro.domain.auth;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.order.Order;

/**
 * Decorator pattern: a decorator around a kitchen command.
 *
 * AuthorizedCommand IS-A OrderCommand and HAS-A OrderCommand. It checks the
 * acting staff member's role before passing execute() or undo() on to the
 * command it wraps, so the kitchen and the commands themselves stay unaware of
 * sign-in. Whoever may run a command may also undo it.
 */
public class AuthorizedCommand implements OrderCommand {

    private final OrderCommand wrapped;
    private final CurrentStaff currentStaff;
    private final Set<StaffRole> allowedRoles;

    public AuthorizedCommand(OrderCommand wrapped, CurrentStaff currentStaff, Set<StaffRole> allowedRoles) {
        if (wrapped == null || currentStaff == null || allowedRoles == null || allowedRoles.isEmpty()) {
            throw new IllegalArgumentException("A command, the current staff, and at least one allowed role are required");
        }
        this.wrapped = wrapped;
        this.currentStaff = currentStaff;
        this.allowedRoles = EnumSet.copyOf(allowedRoles);
    }

    @Override
    public void execute() {
        requireAllowed();
        wrapped.execute();
    }

    @Override
    public void undo() {
        requireAllowed();
        wrapped.undo();
    }

    @Override
    public String describe() {
        return wrapped.describe();
    }

        @Override
    public Order getOrder() {
        return wrapped.getOrder();
    }

    /** True if the acting staff member's role may run this command. */
    public boolean isAllowed() {
        Optional<StaffRole> role = currentStaff.role();
        return role.isPresent() && allowedRoles.contains(role.get());
    }

    /** Throws NotAuthorizedException unless the acting role may run this command. */
    public void requireAllowed() {
        if (!isAllowed()) {
            String who = currentStaff.role().map(StaffRole::name).orElse("Someone who is not signed in");
            throw new NotAuthorizedException(who + " is not allowed to: " + wrapped.describe());
        }
    }
}
