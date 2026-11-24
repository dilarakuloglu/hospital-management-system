package com.hospital.controller.web;

import com.hospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Hekim özgeçmiş sayfası (Thymeleaf)
@Controller
public class DoctorPageController {

    private final DoctorService doctorService;
    private final String frontendUrl;

    public DoctorPageController(DoctorService doctorService, @Value("${app.frontend-url}") String frontendUrl) {
        this.doctorService = doctorService;
        this.frontendUrl = frontendUrl;
    }

    // /hekimler/2 → id = 2. Hekim yoksa servis NotFoundException fırlatır
    @GetMapping("/hekimler/{id}")
    public String profile(@PathVariable Long id, Model model) {
        model.addAttribute("doctor", doctorService.getProfile(id));
        model.addAttribute("frontendUrl", frontendUrl);
        return "doctor"; // templates/doctor.html
    }
}
