package com.hospital.service;

import com.hospital.dto.ProfileDto;
import com.hospital.dto.UpdateProfileRequest;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PatientService {

    // Giriş sistemi gelene kadar işlemler bu hasta adına yapılır
    private static final String TEMP_PATIENT_EMAIL = "hasta1@hastane.test";

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientService(PatientRepository patientRepository, AppointmentRepository appointmentRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public Patient currentPatient() {
        return patientRepository.findByUserEmail(TEMP_PATIENT_EMAIL)
                .orElseThrow(() -> new NotFoundException("Hasta bulunamadı"));
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile() {
        return toProfile(currentPatient());
    }

    @Transactional
    public ProfileDto updateProfile(UpdateProfileRequest request) {
        Patient patient = currentPatient();
        patient.setPhone(request.phone());
        patient.setBloodType(request.bloodType());
        return toProfile(patient); // save gerekmez: dirty checking
    }

    private ProfileDto toProfile(Patient patient) {
        LocalDateTime now = LocalDateTime.now();
        ProfileDto.Stats stats = new ProfileDto.Stats(
                appointmentRepository.countUpcoming(patient.getId(), AppointmentStatus.ACTIVE,
                        now.toLocalDate(), now.toLocalTime()),
                appointmentRepository.countByPatientIdAndStatus(patient.getId(), AppointmentStatus.COMPLETED),
                appointmentRepository.countByPatientIdAndStatus(patient.getId(), AppointmentStatus.CANCELLED));
        return ProfileDto.from(patient, stats, now.toLocalDate());
    }
}
