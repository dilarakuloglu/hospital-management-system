package com.hospital.controller.web.admin;

import com.hospital.service.AdminOverviewService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

// Sadece yönetici girebilir (SecurityConfig: /admin/**)
@Controller
public class AdminOverviewController {

    private final AdminOverviewService overviewService;

    public AdminOverviewController(AdminOverviewService overviewService) {
        this.overviewService = overviewService;
    }

    // /admin → bugün, /admin?date=2026-12-08 → o gün
    @GetMapping("/admin")
    public String overview(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           Model model) {
        LocalDate day = date != null ? date : LocalDate.now();
        model.addAttribute("overview", overviewService.getDay(day));
        model.addAttribute("isToday", day.equals(LocalDate.now()));
        return "admin/overview";
    }
}
