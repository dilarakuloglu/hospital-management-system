package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.entity.Appointment;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Gender;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

// Hekimin günlük listesindeki bir satır
public record DoctorAppointmentDto(Long id, @JsonFormat(pattern = "HH:mm") LocalTime time,
                                   String patientName, Integer patientAge, Gender patientGender,
                                   String complaint, AppointmentStatus status, boolean hasRecord) {

    public static DoctorAppointmentDto from(Appointment appointment, LocalDate today) {
        Patient patient = appointment.getPatient();
        Integer age = patient.getBirthDate() == null
                ? null
                : Period.between(patient.getBirthDate(), today).getYears();
        return new DoctorAppointmentDto(
                appointment.getId(),
                appointment.getTime(),
                patient.getUser().getFullName(),
                age,
                patient.getGender(),
                appointment.getComplaint(),
                appointment.getStatus(),
                appointment.getMedicalRecord() != null);
    }
}
