package com.hospital.dto.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Yönetici tatiller sayfası. lastFetchedAt: listenin Nager.Date'ten en son alındığı an (bilinmiyorsa null)
public record AdminHolidaysDto(int year, LocalDateTime lastFetchedAt, List<Row> holidays) {

    // activeAppointments: o güne düşen aktif randevu (tatil listesi değişmeden önce alınmış olabilir)
    public record Row(LocalDate date, String localName, boolean tentative, int activeAppointments, boolean past) {
    }
}
