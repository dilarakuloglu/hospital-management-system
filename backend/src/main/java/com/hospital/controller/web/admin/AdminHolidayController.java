package com.hospital.controller.web.admin;

import com.hospital.exception.BusinessException;
import com.hospital.service.AdminHolidayService;
import com.hospital.service.HolidayService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/tatiller")
public class AdminHolidayController {

    // Nager.Date'in verisi olan makul yıllar; dışındaki adresler 404
    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2100;

    private final AdminHolidayService adminHolidayService;
    private final HolidayService holidayService;

    public AdminHolidayController(AdminHolidayService adminHolidayService, HolidayService holidayService) {
        this.adminHolidayService = adminHolidayService;
        this.holidayService = holidayService;
    }

    // /admin/tatiller → bu yıl, /admin/tatiller?year=2027 → o yıl
    @GetMapping
    public String list(@RequestParam(required = false) Integer year, Model model) {
        int y = year != null ? year : LocalDate.now().getYear();
        if (y < MIN_YEAR || y > MAX_YEAR) {
            return "redirect:/admin/tatiller";
        }
        model.addAttribute("page", adminHolidayService.getYear(y));
        return "admin/holidays";
    }

    @PostMapping("/guncelle")
    public String refresh(@RequestParam int year, RedirectAttributes redirect) {
        try {
            int count = holidayService.refreshYear(year);
            redirect.addFlashAttribute("message", year + " tatilleri Nager.Date'ten güncellendi: " + count + " tatil.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tatiller?year=" + year;
    }
}
