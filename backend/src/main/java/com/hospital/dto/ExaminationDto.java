package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.entity.Appointment;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Gender;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

// Muayene kaydı ekranı: üstte hasta ve randevu bilgisi, altta kayıt alanları (henüz kayıt yoksa boş)
public record ExaminationDto(Long appointmentId, LocalDate date, @JsonFormat(pattern = "HH:mm") LocalTime time,
                             AppointmentStatus status, String patientName, Integer patientAge,
                             Gender patientGender, String bloodType, String complaint,
                             String diagnosis, String findings, String treatment) {

    public static ExaminationDto from(Appointment appointment, LocalDate today) {
        Patient patient = appointment.getPatient();
        MedicalRecord record = appointment.getMedicalRecord();
        Integer age = patient.getBirthDate() == null
                ? null
                : Period.between(patient.getBirthDate(), today).getYears();
        return new ExaminationDto(
                appointment.getId(),
                appointment.getDate(),
                appointment.getTime(),
                appointment.getStatus(),
                patient.getUser().getFullName(),
                age,
                patient.getGender(),
                patient.getBloodType(),
                appointment.getComplaint(),
                record == null ? null : record.getDiagnosis(),
                record == null ? null : record.getFindings(),
                record == null ? null : record.getTreatment());
    }
}
