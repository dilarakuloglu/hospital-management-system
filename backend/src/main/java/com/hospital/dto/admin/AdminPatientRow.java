package com.hospital.dto.admin;

import java.time.LocalDate;

// Hastalar listesinin bir satırı. upcoming: yaklaşan aktif randevu sayısı
public record AdminPatientRow(Long id, String fullName, String tcNo, String email, String phone, LocalDate birthDate,
                              long upcoming) {
}
