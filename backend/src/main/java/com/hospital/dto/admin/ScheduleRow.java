package com.hospital.dto.admin;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

// Çalışma saatleri tablosunun bir satırı: o gün çalışıyor mu, hangi saatler arası
@Getter
@Setter
@NoArgsConstructor
public class ScheduleRow {

    private DayOfWeek day;
    private boolean working;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime start;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime end;

    public ScheduleRow(DayOfWeek day, boolean working, LocalTime start, LocalTime end) {
        this.day = day;
        this.working = working;
        this.start = start;
        this.end = end;
    }

    // Şablonda gün adı: "Pazartesi" (bozuk gönderilmiş formda gün boş gelebilir)
    public String getDayName() {
        return day == null ? "" : day.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("tr"));
    }
}
