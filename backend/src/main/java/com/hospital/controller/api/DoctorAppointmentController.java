package com.hospital.controller.api;

import com.hospital.dto.DoctorAppointmentDto;
import com.hospital.dto.ExaminationDto;
import com.hospital.dto.MedicalRecordRequest;
import com.hospital.service.DoctorAppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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

    @GetMapping("/{id}/record")
    public ExaminationDto getExamination(@PathVariable Long id) {
        return doctorAppointmentService.getExamination(id);
    }

    // PUT: aynı istek iki kez gönderilse de sonuç aynı (ilk seferde oluşturur, sonra günceller)
    @PutMapping("/{id}/record")
    public ExaminationDto saveRecord(@PathVariable Long id, @Valid @RequestBody MedicalRecordRequest request) {
        return doctorAppointmentService.saveRecord(id, request);
    }

    @PatchMapping("/{id}/no-show")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markNoShow(@PathVariable Long id) {
        doctorAppointmentService.markNoShow(id);
    }
}
