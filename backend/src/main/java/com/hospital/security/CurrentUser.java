package com.hospital.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// Bu isteği yapan, giriş yapmış kullanıcı. Spring Security her istekte oturumdan alıp SecurityContext'e koyar
public final class CurrentUser {

    private CurrentUser() {
    }

    public static AppUserDetails get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUserDetails user) {
            return user;
        }
        throw new AccessDeniedException("Giriş yapılmamış");
    }

    public static Long id() {
        return get().getId();
    }
}
