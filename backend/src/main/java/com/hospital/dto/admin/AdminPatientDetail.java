package com.hospital.dto.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// Hasta detay sayfasının üst kısmı ve randevu geçmişi. Kimlik bilgileri ayrıca formda (AdminPatientForm)
public record AdminPatientDetail(Long id, String fullName, String email, String phone, String bloodType,
                                 LocalDateTime registeredAt, List<Visit> appointments) {

    public record Visit(LocalDate date, LocalTime time, String doctorName, String departmentName, String status) {
    }
}
