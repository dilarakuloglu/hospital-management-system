package com.hospital.controller.api;

import com.hospital.dto.AppointmentConfirmationDto;
import com.hospital.dto.CreateAppointmentRequest;
import com.hospital.dto.MedicalRecordDto;
import com.hospital.dto.MyAppointmentsDto;
import com.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public MyAppointmentsDto getMyAppointments() {
        return appointmentService.getMyAppointments();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentConfirmationDto create(@Valid @RequestBody CreateAppointmentRequest request) {
        return appointmentService.create(request);
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
    }

    @GetMapping("/{id}/record")
    public MedicalRecordDto getRecord(@PathVariable Long id) {
        return appointmentService.getRecord(id);
    }
}
