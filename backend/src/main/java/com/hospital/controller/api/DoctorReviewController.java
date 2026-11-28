package com.hospital.controller.api;

import com.hospital.dto.DoctorReviewsDto;
import com.hospital.service.DoctorAppointmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DoctorReviewController {

    private final DoctorAppointmentService doctorAppointmentService;

    public DoctorReviewController(DoctorAppointmentService doctorAppointmentService) {
        this.doctorAppointmentService = doctorAppointmentService;
    }

    // Giriş yapan hekime verilen puanlar ve yorumlar
    @GetMapping("/api/doctor/reviews")
    public DoctorReviewsDto getReviews() {
        return doctorAppointmentService.getReviews();
    }
}
