package com.hospital.entity.enums;

/** Randevunun yaşam döngüsü. */
public enum AppointmentStatus {
    ACTIVE,     // alındı, henüz gerçekleşmedi
    CANCELLED,  // hasta ya da yönetici iptal etti
    COMPLETED,  // muayene yapıldı
    NO_SHOW     // hasta gelmedi
}
