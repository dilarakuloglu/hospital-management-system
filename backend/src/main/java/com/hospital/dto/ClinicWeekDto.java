package com.hospital.dto;

import java.time.LocalDate;
import java.util.List;

// Ana sayfadaki "Çalışma saatleri" kutusu: şu anki durum ve haftanın 5 iş günü
public record ClinicWeekDto(boolean openNow, String statusText, List<Day> days, HolidayDto nextHoliday) {

    // holidayName null değilse o gün resmî tatil, poliklinik kapalı
    public record Day(LocalDate date, String label, boolean today, String holidayName) {
    }
}
