package com.hospital.dto;

import com.hospital.entity.Doctor;

// Randevu al ekranındaki hekim kartları için
public record DoctorDto(Long id, String displayName, String roomNumber, Double averageRating, long reviewCount) {

    public static DoctorDto from(Doctor doctor, Double averageRating, long reviewCount) {
        return new DoctorDto(doctor.getId(), doctor.getDisplayName(), doctor.getRoomNumber(), averageRating, reviewCount);
    }
}
