package com.group4bistro.config;

import com.group4bistro.domain.auth.StaffRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SecurityCurrentStaffTests {

    private final SecurityCurrentStaff currentStaff = new SecurityCurrentStaff();

    @AfterEach
    public void clearSignIn() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void signedInUserGetsTheirRole() {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "chef", null, List.of(new SimpleGrantedAuthority("ROLE_CHEF"))));
        assertEquals(Optional.of(StaffRole.CHEF), currentStaff.role());
    }

    @Test
    public void anonymousVisitorHasNoRole() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));
        assertEquals(Optional.empty(), currentStaff.role());
    }

    @Test
    public void callFromTheApplicationItselfRunsAsManager() {
        SecurityContextHolder.clearContext();
        assertEquals(Optional.of(StaffRole.MANAGER), currentStaff.role());
    }
}
