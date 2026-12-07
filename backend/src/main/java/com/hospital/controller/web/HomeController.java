package com.hospital.controller.web;

import com.hospital.dto.DepartmentOverviewDto;
import com.hospital.service.ClinicHoursService;
import com.hospital.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.List;

// Herkese açık ana sayfa (Thymeleaf)
@Controller
public class HomeController {

    private final DepartmentService departmentService;
    private final ClinicHoursService clinicHoursService;

    public HomeController(DepartmentService departmentService, ClinicHoursService clinicHoursService) {
        this.departmentService = departmentService;
        this.clinicHoursService = clinicHoursService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<DepartmentOverviewDto> departments = departmentService.getOverview();
        int doctorCount = departments.stream().mapToInt(d -> d.doctors().size()).sum();

        model.addAttribute("departments", departments);
        model.addAttribute("doctorCount", doctorCount);
        model.addAttribute("week", clinicHoursService.getWeek(LocalDateTime.now()));
        return "index"; // templates/index.html
    }
}
