package com.hospital.controller.web;

import com.hospital.security.AppUserDetails;
import com.hospital.security.RoleRedirectHandler;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final RoleRedirectHandler roleRedirectHandler;

    public LoginController(RoleRedirectHandler roleRedirectHandler) {
        this.roleRedirectHandler = roleRedirectHandler;
    }

    // Formun gönderildiği POST /login'i Spring Security karşılar; burada sadece sayfa gösterilir
    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal AppUserDetails user) {
        // Zaten giriş yapmış biri kendi ekranına gönderilir
        if (user != null) {
            return "redirect:" + roleRedirectHandler.homeUrl(user.getRole());
        }
        return "login";
    }
}
