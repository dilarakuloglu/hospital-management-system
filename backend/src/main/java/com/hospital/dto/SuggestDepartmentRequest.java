package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Randevu al ekranındaki "Şikâyetinize göre bölüm önerelim" kutusu
public record SuggestDepartmentRequest(
        @NotBlank(message = "Şikâyetinizi yazın")
        @Size(max = 500, message = "En fazla 500 karakter yazabilirsiniz")
        String text) {
}
