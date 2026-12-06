package com.backend.ms_security.authorization;

import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import com.backend.ms_security.service.PermissionService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DynamicAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {
    private static final Pattern USER_PROFILE_PATH = Pattern.compile("^/api/users/(\\d+)/profile/?$");

    private final PermissionService permissionService;

    @Override
    public AuthorizationDecision authorize(
            Supplier<? extends Authentication> authenticationSupplier,
            RequestAuthorizationContext context
    ) {
        Authentication authentication = authenticationSupplier.get();

        if (authentication == null || !authentication.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        Long userId;
        try {
            userId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            return new AuthorizationDecision(false);
        }

        if (isOwnProfileRequest(userId, context.getRequest().getServletPath())) {
            return new AuthorizationDecision(true);
        }

        String method = context.getRequest().getMethod();
        String url = context.getRequest().getRequestURI();
        boolean permitted = permissionService.hasPermission(userId, method, url);
        return new AuthorizationDecision(permitted);
    }

    private boolean isOwnProfileRequest(Long userId, String path) {
        Matcher profilePath = USER_PROFILE_PATH.matcher(path);
        if (!profilePath.matches()) {
            return false;
        }

        try {
            return userId.equals(Long.valueOf(profilePath.group(1)));
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
