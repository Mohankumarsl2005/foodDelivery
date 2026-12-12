package com.fooddelivery.common.util;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

/** Helpers for resolving the authenticated principal in controllers. */
public final class AuthUtils {

    private AuthUtils() {
    }

    /** @return the authenticated user's email, or null when unauthenticated. */
    public static String getEmailOrNull(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return authentication.getName();
    }

    /** @return the authenticated user's email, or throws a 403 AccessDeniedException. */
    public static String requireEmail(Authentication authentication) {
        String email = getEmailOrNull(authentication);
        if (email == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        return email;
    }
}
