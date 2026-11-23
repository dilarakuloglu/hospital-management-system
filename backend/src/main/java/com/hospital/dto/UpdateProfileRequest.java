package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Profilim ekranında hastanın değiştirebildiği alanlar
public record UpdateProfileRequest(
        @NotBlank(message = "Telefon boş olamaz")
        @Pattern(regexp = "05\\d{9}", message = "Telefon 05 ile başlayan 11 haneli olmalı")
        String phone,

        // Boş bırakılabilir: hasta kan grubunu bilmiyor olabilir
        @Pattern(regexp = "(A|B|AB|0) Rh[+-]", message = "Geçersiz kan grubu")
        String bloodType) {
}
