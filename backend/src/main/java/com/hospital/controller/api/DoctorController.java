package com.hospital.controller.api;

import com.hospital.dto.DayAvailabilityDto;
import com.hospital.dto.DoctorProfileDto;
import com.hospital.service.AvailabilityService;
import com.hospital.service.DoctorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final AvailabilityService availabilityService;
    private final DoctorService doctorService;

    public DoctorController(AvailabilityService availabilityService, DoctorService doctorService) {
        this.availabilityService = availabilityService;
        this.doctorService = doctorService;
    }

    // Randevu ekranındaki özgeçmiş paneli; Thymeleaf hekim sayfasıyla aynı veri
    @GetMapping("/{id}/profile")
    public DoctorProfileDto getProfile(@PathVariable Long id) {
        return doctorService.getProfile(id);
    }

    @GetMapping("/{id}/availability")
    public List<DayAvailabilityDto> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return availabilityService.getAvailability(id, from, to);
    }
}
