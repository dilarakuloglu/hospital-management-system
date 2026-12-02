package com.hospital.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// CSRF token'ı normalde sadece bir sayfa onu kullanınca (Thymeleaf formu) üretilip çereze yazılır.
// React sadece API çağırdığı için token'ı her istekte okuyup XSRF-TOKEN çerezinin hep hazır olmasını sağlıyoruz.
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            token.getToken(); // okumak, çerezin yazılması için yeterli
        }
        chain.doFilter(request, response);
    }
}
