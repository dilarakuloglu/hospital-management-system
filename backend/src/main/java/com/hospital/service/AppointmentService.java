package com.hospital.service;

import com.hospital.dto.AppointmentConfirmationDto;
import com.hospital.dto.CreateAppointmentRequest;
import com.hospital.dto.DayAvailabilityDto;
import com.hospital.dto.MedicalRecordDto;
import com.hospital.dto.MyAppointmentsDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Gender;
import com.hospital.exception.BusinessException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private static final Duration CANCEL_DEADLINE = Duration.ofHours(24);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientService patientService;
    private final AvailabilityService availabilityService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientService patientService,
                              AvailabilityService availabilityService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientService = patientService;
        this.availabilityService = availabilityService;
    }

    @Transactional
    public AppointmentConfirmationDto create(CreateAppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> NotFoundException.of("Hekim", request.doctorId()));
        Patient patient = patientService.currentPatient();

        // Ekran bu bölümü zaten kilitliyor; doğrudan istek atan olursa diye sunucu da kontrol eder
        if (!doctor.getDepartment().accepts(patient.getGender())) {
            String who = doctor.getDepartment().getOnlyGender() == Gender.FEMALE ? "kadın" : "erkek";
            throw new BusinessException("Bu bölüm yalnızca " + who + " hastalara hizmet verir");
        }

        if (!isSlotAvailable(doctor.getId(), request.date(), request.time())) {
            throw new BusinessException("Seçilen saat müsait değil, lütfen başka bir saat seçin");
        }
        // Hasta aynı anda iki yerde olamaz: başka hekimdeki randevusuyla çakışıyor mu
        Optional<Appointment> conflict = availabilityService.findPatientConflict(
                patient.getId(), doctor.getId(), request.date(), request.time());
        if (conflict.isPresent()) {
            Appointment other = conflict.get();
            throw new BusinessException("Bu saatle çakışan bir randevunuz var: " + other.getTime() + ", "
                    + other.getDoctor().getDepartment().getName() + ", " + other.getDoctor().getDisplayName());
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

    @Transactional(readOnly = true)
    public MyAppointmentsDto getMyAppointments() {
        LocalDateTime now = LocalDateTime.now();
        List<MyAppointmentsDto.Item> upcoming = new ArrayList<>();
        List<MyAppointmentsDto.Item> past = new ArrayList<>();

        Long patientId = patientService.currentPatient().getId();

        // Liste en yeni randevudan eskiye doğru geliyor
        for (Appointment appointment : appointmentRepository.findByPatientIdOrderByDateDescTimeDesc(patientId)) {
            if (isUpcoming(appointment, now)) {
                upcoming.add(MyAppointmentsDto.Item.from(appointment, canCancel(appointment, now)));
            } else {
                past.add(MyAppointmentsDto.Item.from(appointment, false));
            }
        }
        Collections.reverse(upcoming); // yaklaşanlarda en yakın tarih önce
        return new MyAppointmentsDto(upcoming, past);
    }

    @Transactional
    public void cancel(Long appointmentId) {
        Appointment appointment = findOwnAppointment(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.ACTIVE) {
            throw new BusinessException("Sadece aktif randevular iptal edilebilir");
        }
        if (!canCancel(appointment, LocalDateTime.now())) {
            throw new BusinessException("Randevuya 24 saatten az kaldığı için iptal edilemez");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED); // save gerekmez, transaction sonunda kaydedilir
    }

    // Hasta sadece kendi muayene sonucunu görebilir
    @Transactional(readOnly = true)
    public MedicalRecordDto getRecord(Long appointmentId) {
        Appointment appointment = findOwnAppointment(appointmentId);
        if (appointment.getMedicalRecord() == null) {
            throw new NotFoundException("Bu randevu için muayene sonucu henüz girilmedi");
        }
        return MedicalRecordDto.from(appointment.getMedicalRecord());
    }

    // Başkasının randevusu "yok" sayılır, varlığı bile belli edilmez
    private Appointment findOwnAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.of("Randevu", appointmentId));
        if (!appointment.getPatient().getId().equals(patientService.currentPatient().getId())) {
            throw NotFoundException.of("Randevu", appointmentId);
        }
        return appointment;
    }

    private boolean isUpcoming(Appointment appointment, LocalDateTime now) {
        return appointment.getStatus() == AppointmentStatus.ACTIVE && startOf(appointment).isAfter(now);
    }

    private boolean canCancel(Appointment appointment, LocalDateTime now) {
        return appointment.getStatus() == AppointmentStatus.ACTIVE
                && startOf(appointment).isAfter(now.plus(CANCEL_DEADLINE));
    }

    private LocalDateTime startOf(Appointment appointment) {
        return LocalDateTime.of(appointment.getDate(), appointment.getTime());
    }

    // Kuralları tekrar yazmak yerine ekranın kullandığı müsaitlik hesabına sorulur
    private boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        DayAvailabilityDto day = availabilityService.getAvailability(doctorId, date, date, null).get(0);
        return day.open() && day.slots().stream()
                .anyMatch(slot -> slot.time().equals(time) && slot.available());
    }

    private String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
