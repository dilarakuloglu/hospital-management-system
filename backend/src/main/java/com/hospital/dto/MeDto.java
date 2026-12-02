package com.hospital.dto;

import com.hospital.entity.enums.Role;

// React'in "kim giriş yaptı?" sorusunun cevabı (GET /api/me)
public record MeDto(Long id, String displayName, Role role) {
}
