package com.edu.plataforma.util;

import com.edu.plataforma.model.User;
import com.edu.plataforma.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

/**
 * Utilidad centralizada para extraer información del usuario autenticado.
 * Reemplaza la duplicaci\u00f3n de getEmailFromAuth() y getAuthenticatedUser()
 * que aparec\u00eda en 6 clases diferentes.
 */
@Component
public class SecurityUtils {

    private final UserService userService;

    public SecurityUtils(UserService userService) {
        this.userService = userService;
    }

    /**
     * Extrae el email del principal de Authentication.
     * Funciona tanto para JWT (email directo) como para OAuth2/Google.
     */
    public String getEmailFromAuth(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            throw new IllegalArgumentException("Usuario no autenticado");
        }
        if (auth.getPrincipal() instanceof OAuth2User oAuth2User) {
            return oAuth2User.getAttribute("email");
        }
        return auth.getName();
    }

    /**
     * Obtiene la entidad User completa desde la base de datos.
     */
    public User getAuthenticatedUser(Authentication auth) {
        String email = getEmailFromAuth(auth);
        return userService.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + email));
    }
}
