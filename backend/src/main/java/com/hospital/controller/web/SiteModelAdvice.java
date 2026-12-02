package com.hospital.controller.web;

import com.hospital.dto.DepartmentDto;
import com.hospital.entity.enums.Role;
import com.hospital.security.AppUserDetails;
import com.hospital.security.RoleRedirectHandler;
import com.hospital.service.DepartmentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

// Bütün Thymeleaf sayfalarının ortak parçalarının (üst çubuk, footer) ihtiyaç duyduğu veriler.
// @ModelAttribute metotları bu paketteki her controller metodundan önce çalışır ve sonucunu modele ekler.
@ControllerAdvice(basePackages = "com.hospital.controller.web")
public class SiteModelAdvice {

    private final DepartmentService departmentService;
    private final RoleRedirectHandler roleRedirectHandler;
    private final String frontendUrl;

    public SiteModelAdvice(DepartmentService departmentService, RoleRedirectHandler roleRedirectHandler,
                           @Value("${app.frontend-url}") String frontendUrl) {
        this.departmentService = departmentService;
        this.roleRedirectHandler = roleRedirectHandler;
        this.frontendUrl = frontendUrl;
    }

    // Footer'daki bölüm listesi
    @ModelAttribute("footerDepartments")
    public List<DepartmentDto> footerDepartments() {
        return departmentService.getAll();
    }

    // "Online randevu al" butonlarının gittiği React uygulaması
    @ModelAttribute("frontendUrl")
    public String frontendUrl() {
        return frontendUrl;
    }

    // Üst çubuktaki "Randevularım" linki: hasta ve hekim kendi React ekranına gider.
    // Giriş yapılmamışsa veya yöneticiyse (paneli henüz yok) link gösterilmez
    @ModelAttribute("homeUrl")
    public String homeUrl(@AuthenticationPrincipal AppUserDetails user) {
        if (user == null || user.getRole() == Role.ADMIN) {
            return null;
        }
        return roleRedirectHandler.homeUrl(user.getRole());
    }
}
