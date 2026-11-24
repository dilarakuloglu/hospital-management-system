package com.hospital.controller.web;

import com.hospital.service.DoctorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Hekim özgeçmiş sayfası (Thymeleaf)
@Controller
public class DoctorPageController {

    private final DoctorService doctorService;

    public DoctorPageController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // /hekimler/2 → id = 2. Hekim yoksa servis NotFoundException fırlatır
    @GetMapping("/hekimler/{id}")
    public String profile(@PathVariable Long id, Model model) {
        model.addAttribute("doctor", doctorService.getProfile(id));
        return "doctor"; // templates/doctor.html
    }
}
