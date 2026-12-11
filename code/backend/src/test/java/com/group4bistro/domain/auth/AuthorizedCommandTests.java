package com.group4bistro.domain.auth;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.group4bistro.domain.kitchen.OrderCommand;
import com.group4bistro.domain.order.Order;

public class AuthorizedCommandTests {

    private final List<String> calls = new ArrayList<>();

    private final OrderCommand cancel = new OrderCommand() {
        @Override
        public void execute() {
            calls.add("execute");
        }

        @Override
        public void undo() {
            calls.add("undo");
        }

        @Override
        public String describe() {
            return "Cancel order ORD-1001";
        }

                @Override
        public Order getOrder() {
            return null;
        }
    };

    private AuthorizedCommand guardedFor(StaffRole actingRole) {
        CurrentStaff staff = () -> Optional.ofNullable(actingRole);
        return new AuthorizedCommand(cancel, staff, EnumSet.of(StaffRole.CHEF, StaffRole.MANAGER));
    }

    @Test
    public void allowedRolePassesExecuteAndUndoThrough() {
        AuthorizedCommand command = guardedFor(StaffRole.CHEF);
        command.execute();
        command.undo();
        assertEquals(List.of("execute", "undo"), calls);
    }

    @Test
    public void otherRoleIsRefusedAndTheWrappedCommandNeverRuns() {
        AuthorizedCommand command = guardedFor(StaffRole.WAITER);
        NotAuthorizedException refused = assertThrows(NotAuthorizedException.class, command::execute);
        assertTrue(refused.getMessage().contains("WAITER"));
        assertThrows(NotAuthorizedException.class, command::undo);
        assertTrue(calls.isEmpty());
    }

    @Test
    public void nobodySignedInIsRefused() {
        AuthorizedCommand command = guardedFor(null);
        assertFalse(command.isAllowed());
        assertThrows(NotAuthorizedException.class, command::execute);
        assertTrue(calls.isEmpty());
    }

    @Test
    public void describeComesFromTheWrappedCommand() {
        assertEquals("Cancel order ORD-1001", guardedFor(StaffRole.WAITER).describe());
    }
}
