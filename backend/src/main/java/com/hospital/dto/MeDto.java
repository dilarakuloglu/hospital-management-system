package com.hospital.dto;

import com.hospital.entity.enums.Gender;
import com.hospital.entity.enums.Role;

// React'in "kim giriş yaptı?" sorusunun cevabı (GET /api/me)
// gender sadece hastalarda dolu; randevu ekranı "yalnızca kadın hastalar" bölümünü buna göre kilitler
public record MeDto(Long id, String displayName, Role role, Gender gender) {
}
