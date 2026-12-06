package com.backend.ms_security.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.backend.ms_security.dto.auth.MeResponseDTO;
import com.backend.ms_security.service.AuthService;
import com.backend.ms_security.service.PermissionService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoints internos consumidos por ms_negocio. Solo pueden consultarlos usuarios
 * autenticados que tengan permiso para iniciar chats (evita enumerar usuarios).
 */
@RestController
@RequestMapping("/api/internal/security/usuarios")
@RequiredArgsConstructor
public class InternalUserLookupController {
    /** Permiso requerido para buscar usuarios por correo: crear una conversacion de chat. */
    private static final String CHAT_CREATE_METHOD = "POST";
    private static final String CHAT_CREATE_URL = "/api/v1/chat/conversaciones";

    private final AuthService authService;
    private final PermissionService permissionService;

    @GetMapping("/por-correo")
    public MeResponseDTO findByEmail(
            @RequestParam("correo") String correo,
            JwtAuthenticationToken authentication) {

        Long callerId = Long.valueOf(authentication.getToken().getSubject());
        if (!permissionService.hasPermission(callerId, CHAT_CREATE_METHOD, CHAT_CREATE_URL)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tiene permiso para buscar usuarios por correo.");
        }
        return authService.findByEmail(correo.trim());
    }
}
