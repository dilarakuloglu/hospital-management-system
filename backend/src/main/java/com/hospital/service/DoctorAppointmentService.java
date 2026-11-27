package com.hospital.service;

import com.hospital.dto.DoctorAppointmentDto;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Hekim ekranlarının iş kuralları: günlük liste (sonra muayene kaydı ve "gelmedi")
@Service
public class DoctorAppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;

    public DoctorAppointmentService(AppointmentRepository appointmentRepository, DoctorService doctorService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorService = doctorService;
    }

    // İptal edilen randevular hekimi ilgilendirmez, listeye gelmez
    @Transactional(readOnly = true)
    public List<DoctorAppointmentDto> getDay(LocalDate date) {
        Long doctorId = doctorService.currentDoctor().getId();
        LocalDate today = LocalDate.now();
        return appointmentRepository
                .findByDoctorIdAndDateAndStatusNotOrderByTimeAsc(doctorId, date, AppointmentStatus.CANCELLED)
                .stream()
                .map(appointment -> DoctorAppointmentDto.from(appointment, today))
                .toList();
    }
}
