package com.hospital.controller.api;

import com.hospital.dto.DoctorAppointmentDto;
import com.hospital.service.DoctorAppointmentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// "/api/doctor": giriş yapan hekimin kendi ekranları ("/api/doctors" ise herkese açık hekim listesi)
@RestController
@RequestMapping("/api/doctor/appointments")
public class DoctorAppointmentController {

    private final DoctorAppointmentService doctorAppointmentService;

    public DoctorAppointmentController(DoctorAppointmentService doctorAppointmentService) {
        this.doctorAppointmentService = doctorAppointmentService;
    }

    // GET /api/doctor/appointments?date=2026-12-08 (tarih verilmezse bugün)
    @GetMapping
    public List<DoctorAppointmentDto> getDay(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return doctorAppointmentService.getDay(date != null ? date : LocalDate.now());
    }
}
