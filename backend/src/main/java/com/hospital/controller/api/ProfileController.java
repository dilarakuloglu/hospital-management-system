package com.hospital.controller.api;

import com.hospital.dto.ProfileDto;
import com.hospital.dto.UpdateProfileRequest;
import com.hospital.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final PatientService patientService;

    public ProfileController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public ProfileDto getProfile() {
        return patientService.getProfile();
    }

    @PutMapping
    public ProfileDto updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return patientService.updateProfile(request);
    }
}
