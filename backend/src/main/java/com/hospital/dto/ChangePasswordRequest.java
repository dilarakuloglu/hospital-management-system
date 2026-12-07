package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Profilim ekranındaki "Şifre değiştir" formu. Kural kayıt formundakiyle aynı
public record ChangePasswordRequest(
        @NotBlank(message = "Mevcut şifrenizi yazın")
        String currentPassword,

        @NotBlank(message = "Yeni şifre boş olamaz")
        @Pattern(regexp = "^$|(?=.*[A-Za-zÇĞİÖŞÜçğıöşü])(?=.*\\d).{8,}",
                message = "Yeni şifre en az 8 karakter olmalı, harf ve rakam içermeli")
        String newPassword,

        @NotBlank(message = "Yeni şifreyi tekrar yazın")
        String newPasswordRepeat) {
}
