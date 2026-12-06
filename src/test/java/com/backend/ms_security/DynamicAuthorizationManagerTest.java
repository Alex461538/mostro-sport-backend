package com.backend.ms_security;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import com.backend.ms_security.authorization.DynamicAuthorizationManager;
import com.backend.ms_security.service.PermissionService;

class DynamicAuthorizationManagerTest {
    private final PermissionService permissionService = mock(PermissionService.class);
    private final DynamicAuthorizationManager authorizationManager =
            new DynamicAuthorizationManager(permissionService);

    @ParameterizedTest
    @MethodSource("profileMethods")
    void shouldAllowEveryMethodOnTheAuthenticatedUsersProfile(String method) {
        AuthorizationDecision decision = authorize("42", method, "/api/users/42/profile");

        assertTrue(decision.isGranted());
        verifyNoInteractions(permissionService);
    }

    @Test
    void shouldUseDynamicPermissionsForAnotherUsersProfile() {
        when(permissionService.hasPermission(42L, "GET", "/api/users/43/profile")).thenReturn(false);

        AuthorizationDecision decision = authorize("42", "GET", "/api/users/43/profile");

        assertFalse(decision.isGranted());
        verify(permissionService).hasPermission(42L, "GET", "/api/users/43/profile");
    }

    private AuthorizationDecision authorize(String subject, String method, String path) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(subject);
        when(authentication.isAuthenticated()).thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(method);
        request.setRequestURI(path);
        request.setServletPath(path);
        Supplier<Authentication> authenticationSupplier = () -> authentication;

        return authorizationManager.authorize(
                authenticationSupplier,
                new RequestAuthorizationContext(request)
        );
    }

    private static Stream<String> profileMethods() {
        return Stream.of("GET", "POST", "PUT", "DELETE");
    }
}
