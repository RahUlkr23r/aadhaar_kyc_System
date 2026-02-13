package com.aadhaarkyc.application.config;

import com.aadhaarkyc.application.exception.UnauthorizedException;
import com.aadhaarkyc.application.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    /* =========================
       GET CURRENT USER ENTITY
       ========================= */
    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User user) {
            return user;
        }

        throw new UnauthorizedException("Invalid user principal");
    }

    /* =========================
       GET CURRENT USER ID (UUID)
       ========================= */
    public static String getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /* =========================
       GET CURRENT USER EMAIL
       ========================= */
    public static String getCurrentUserEmail() {
        return getCurrentUser().getEmail();
    }

    /* =========================
       GET USERNAME (EMAIL)
       ========================= */
    public static String getUsername() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }

        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            return userDetails.getUsername(); // email
        }

        throw new UnauthorizedException("User details not found");
    }
}
