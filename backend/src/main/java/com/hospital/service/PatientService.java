package com.hospital.service;

import com.hospital.dto.ProfileDto;
import com.hospital.dto.UpdateProfileRequest;
import com.hospital.entity.Patient;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.PatientRepository;
import com.hospital.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // Giriş yapan kullanıcının hasta kaydı
    public Patient currentPatient() {
        return patientRepository.findByUserId(CurrentUser.id())
                .orElseThrow(() -> new NotFoundException("Hasta bulunamadı"));
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile() {
        return ProfileDto.from(currentPatient(), LocalDate.now());
    }

    @Transactional
    public ProfileDto updateProfile(UpdateProfileRequest request) {
        Patient patient = currentPatient();
        patient.setPhone(request.phone());
        patient.setBloodType(request.bloodType());
        return ProfileDto.from(patient, LocalDate.now()); // save gerekmez: dirty checking
    }
}
