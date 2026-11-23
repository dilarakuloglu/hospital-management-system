package com.hospital.dto;

import com.hospital.entity.Patient;
import com.hospital.entity.enums.Gender;

import java.time.LocalDate;
import java.time.Period;

// Profilim ekranı için hastanın bilgileri ve randevu özeti
public record ProfileDto(String fullName, String email, String maskedTcNo, LocalDate birthDate, Integer age,
                         Gender gender, String bloodType, String phone, Stats stats) {

    public record Stats(long upcoming, long completed, long cancelled) {
    }

    public static ProfileDto from(Patient patient, Stats stats, LocalDate today) {
        LocalDate birthDate = patient.getBirthDate();
        Integer age = birthDate == null ? null : Period.between(birthDate, today).getYears();
        return new ProfileDto(
                patient.getUser().getFullName(),
                patient.getUser().getEmail(),
                maskTcNo(patient.getTcNo()),
                birthDate,
                age,
                patient.getGender(),
                patient.getBloodType(),
                patient.getPhone(),
                stats);
    }

    // 10000000146 → 100******46: tam numara tarayıcıya hiç gönderilmez
    private static String maskTcNo(String tcNo) {
        return tcNo.substring(0, 3) + "*".repeat(6) + tcNo.substring(9);
    }
}
