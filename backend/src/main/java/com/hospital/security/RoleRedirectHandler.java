package com.hospital.security;

import com.hospital.entity.enums.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Giriş başarılı olunca kullanıcıyı rolüne göre kendi ekranına gönderir
@Component
public class RoleRedirectHandler implements AuthenticationSuccessHandler {

    private final String frontendUrl;

    public RoleRedirectHandler(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        AppUserDetails user = (AppUserDetails) authentication.getPrincipal();
        response.sendRedirect(homeUrl(user.getRole()));
    }

    public String homeUrl(Role role) {
        return switch (role) {
            case PATIENT -> frontendUrl;
            // React giriş yapan kullanıcıyı okuyana kadar hekim ekranı adresten seçiliyor
            case DOCTOR -> frontendUrl + "/?rol=hekim";
            // Yönetici paneli henüz yok; gelince "/admin" olacak
            case ADMIN -> "/";
        };
    }
}
