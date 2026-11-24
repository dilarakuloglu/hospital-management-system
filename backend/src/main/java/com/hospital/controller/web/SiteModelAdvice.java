package com.hospital.controller.web;

import com.hospital.dto.DepartmentDto;
import com.hospital.service.DepartmentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

// Bütün Thymeleaf sayfalarının ortak parçalarının (üst çubuk, footer) ihtiyaç duyduğu veriler.
// @ModelAttribute metotları bu paketteki her controller metodundan önce çalışır ve sonucunu modele ekler.
@ControllerAdvice(basePackages = "com.hospital.controller.web")
public class SiteModelAdvice {

    private final DepartmentService departmentService;
    private final String frontendUrl;

    public SiteModelAdvice(DepartmentService departmentService, @Value("${app.frontend-url}") String frontendUrl) {
        this.departmentService = departmentService;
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
}
