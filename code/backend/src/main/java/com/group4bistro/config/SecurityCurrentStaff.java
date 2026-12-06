package com.group4bistro.config;

import com.group4bistro.domain.auth.CurrentStaff;
import com.group4bistro.domain.auth.StaffRole;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Supplies the domain's CurrentStaff from the signed-in Spring Security user,
 * so AuthorizedCommand can check roles without the domain importing Spring.
 *
 * When there is no authentication at all, the call comes from the application
 * itself (such as the startup demo), not from a web request, and runs with
 * manager rights. Web requests always carry an authentication, and the
 * security rules turn away anonymous ones before they reach the kitchen.
 */
@Component
public class SecurityCurrentStaff implements CurrentStaff {

    @Override
    public Optional<StaffRole> role() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return Optional.of(StaffRole.MANAGER);
        }
        return roleOf(authentication);
    }

    /** The staff role granted to a signed-in user, or empty for an anonymous or unknown user. */
    public static Optional<StaffRole> roleOf(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name != null && name.startsWith("ROLE_")) {
                for (StaffRole role : StaffRole.values()) {
                    if (role.name().equals(name.substring("ROLE_".length()))) {
                        return Optional.of(role);
                    }
                }
            }
        }
        return Optional.empty();
    }
}
