package com.tekup.weekflow.util;

import com.tekup.weekflow.model.User;
import com.tekup.weekflow.security.WeekFlowUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof WeekFlowUserDetails details)) {
            throw new IllegalStateException("No authenticated user");
        }
        return details.getUser();
    }

    public static String currentUserId() {
        return currentUser().getId();
    }
}
