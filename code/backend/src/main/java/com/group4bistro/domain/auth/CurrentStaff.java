package com.group4bistro.domain.auth;

import java.util.Optional;

/**
 * Tells the domain which staff role is acting right now, without the domain
 * knowing how sign-in works. The web layer supplies an implementation backed
 * by the signed-in user.
 */
public interface CurrentStaff {

    /** The role of whoever is acting, or empty if nobody is signed in. */
    Optional<StaffRole> role();
}
