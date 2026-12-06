package com.hospital.dto.admin;

import java.time.LocalDate;
import java.util.List;

// Yönetici tatiller sayfası
public record AdminHolidaysDto(int year, List<Row> holidays) {

    // activeAppointments: o güne düşen aktif randevu (tatil listesi değişmeden önce alınmış olabilir)
    public record Row(LocalDate date, String localName, boolean tentative, int activeAppointments, boolean past) {
    }
}
