package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

// Randevu al ekranında "Randevuyu onayla"ya basınca gönderilen veri
public record CreateAppointmentRequest(
        @NotNull(message = "Hekim seçilmedi") Long doctorId,
        @NotNull(message = "Tarih seçilmedi") LocalDate date,
        @NotNull(message = "Saat seçilmedi") LocalTime time,
        @Size(max = 500, message = "Şikâyet en fazla 500 karakter olabilir") String complaint) {
}
