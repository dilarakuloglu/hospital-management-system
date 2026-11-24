package com.hospital.controller.web;

import com.hospital.dto.DepartmentOverviewDto;
import com.hospital.service.DepartmentService;
import com.hospital.service.HolidayService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

// Herkese açık ana sayfa (Thymeleaf)
@Controller
public class HomeController {

    private final DepartmentService departmentService;
    private final HolidayService holidayService;

    public HomeController(DepartmentService departmentService, HolidayService holidayService) {
        this.departmentService = departmentService;
        this.holidayService = holidayService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<DepartmentOverviewDto> departments = departmentService.getOverview();
        int doctorCount = departments.stream().mapToInt(d -> d.doctors().size()).sum();

        model.addAttribute("departments", departments);
        model.addAttribute("doctorCount", doctorCount);
        // Tatil bulunamazsa (servis kapalıysa) null gider, şablon o kutuyu hiç göstermez
        model.addAttribute("nextHoliday", holidayService.findNextHoliday(LocalDate.now()).orElse(null));
        return "index"; // templates/index.html
    }
}
