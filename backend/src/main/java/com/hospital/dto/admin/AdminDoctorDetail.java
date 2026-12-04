package com.hospital.dto.admin;

import java.time.LocalDate;
import java.util.List;

// Hekim detay sayfasının formlar dışındaki bilgileri
public record AdminDoctorDetail(Long id, String displayName, String email, String departmentName, boolean enabled,
                                int futureAppointmentCount, List<Leave> leaves) {

    public record Leave(Long id, LocalDate startDate, LocalDate endDate, String reason, boolean past) {
    }
}
