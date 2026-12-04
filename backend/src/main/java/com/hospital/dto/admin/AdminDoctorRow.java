package com.hospital.dto.admin;

// Hekimler listesinin bir satırı
public record AdminDoctorRow(Long id, String name, String departmentName, String roomNumber, String workingDays,
                             boolean enabled) {
}
