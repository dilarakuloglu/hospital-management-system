package com.hospital.dto.admin;

// Hekim detay sayfasının formlar dışındaki bilgileri
public record AdminDoctorDetail(Long id, String displayName, String email, String departmentName, boolean enabled,
                                int futureAppointmentCount) {
}
