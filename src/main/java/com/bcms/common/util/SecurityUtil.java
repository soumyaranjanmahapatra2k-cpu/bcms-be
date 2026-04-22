package com.bcms.common.util;

import com.bcms.common.exception.UnauthorizedException;
import com.bcms.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {
    private SecurityUtil() {}

    public static UserPrincipal currentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw new UnauthorizedException("Not authenticated");
        }
        return up;
    }

    public static String currentUserId() {
        return currentPrincipal().getId();
    }

    public static String currentUserIdOrSystem() {
        try { return currentUserId(); } catch (Exception ex) { return "system"; }
    }

    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
