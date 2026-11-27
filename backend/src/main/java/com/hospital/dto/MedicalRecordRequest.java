package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Muayene kaydı formunda "Kaydet ve tamamla"ya basınca gönderilen veri
public record MedicalRecordRequest(
        @NotBlank(message = "Tanı boş olamaz")
        @Size(max = 300, message = "Tanı en fazla 300 karakter olabilir")
        String diagnosis,

        @Size(max = 1000, message = "Bulgular en fazla 1000 karakter olabilir")
        String findings,

        @Size(max = 1000, message = "Tedavi en fazla 1000 karakter olabilir")
        String treatment) {
}
