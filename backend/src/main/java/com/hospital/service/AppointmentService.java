package com.hospital.service;

import com.hospital.dto.AppointmentConfirmationDto;
import com.hospital.dto.CreateAppointmentRequest;
import com.hospital.dto.DayAvailabilityDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.BusinessException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class AppointmentService {

    // Giriş sistemi gelene kadar randevular bu hasta adına alınır
    private static final String TEMP_PATIENT_EMAIL = "hasta1@hastane.test";

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AvailabilityService availabilityService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository,
                              AvailabilityService availabilityService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.availabilityService = availabilityService;
    }

    @Transactional
    public AppointmentConfirmationDto create(CreateAppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> NotFoundException.of("Hekim", request.doctorId()));
        Patient patient = patientRepository.findByUserEmail(TEMP_PATIENT_EMAIL)
                .orElseThrow(() -> new NotFoundException("Hasta bulunamadı"));

        if (!isSlotAvailable(doctor.getId(), request.date(), request.time())) {
            throw new BusinessException("Seçilen saat müsait değil, lütfen başka bir saat seçin");
        }
        if (appointmentRepository.existsByPatientIdAndDoctorIdAndDateAndStatus(
                patient.getId(), doctor.getId(), request.date(), AppointmentStatus.ACTIVE)) {
            throw new BusinessException("Bu hekimden aynı gün için zaten bir randevunuz var");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDate(request.date());
        appointment.setTime(request.time());
        appointment.setComplaint(blankToNull(request.complaint()));
        appointmentRepository.save(appointment);

        return AppointmentConfirmationDto.from(appointment);
    }

    // Kuralları tekrar yazmak yerine ekranın kullandığı müsaitlik hesabına sorulur
    private boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        DayAvailabilityDto day = availabilityService.getAvailability(doctorId, date, date).get(0);
        return day.open() && day.slots().stream()
                .anyMatch(slot -> slot.time().equals(time) && slot.available());
    }

    private String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
