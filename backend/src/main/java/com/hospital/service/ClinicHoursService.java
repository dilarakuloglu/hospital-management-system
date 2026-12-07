package com.hospital.service;

import com.hospital.dto.ClinicWeekDto;
import com.hospital.dto.HolidayDto;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ClinicHoursService {

    public static final LocalTime OPENS = LocalTime.of(8, 30);
    public static final LocalTime CLOSES = LocalTime.of(17, 0);
    private static final Locale TR = Locale.forLanguageTag("tr");

    private final HolidayService holidayService;

    public ClinicHoursService(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    public ClinicWeekDto getWeek(LocalDateTime now) {
        LocalDate today = now.toLocalDate();

        // Hafta sonu geçen haftayı göstermek anlamsız, gelecek haftaya geçilir
        LocalDate monday = isWeekend(today)
                ? today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                : today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        List<ClinicWeekDto.Day> days = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            LocalDate date = monday.plusDays(i);
            String label = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, TR) + " " + date.getDayOfMonth();
            String holiday = holidayService.findHoliday(date).map(HolidayDto::localName).orElse(null);
            days.add(new ClinicWeekDto.Day(date, label, date.equals(today), holiday));
        }

        boolean openNow = isWorkday(today) && !now.toLocalTime().isBefore(OPENS) && now.toLocalTime().isBefore(CLOSES);
        String status = openNow ? CLOSES + "'de kapanır" : nextOpeningText(now);

        // Tatil bu haftadaysa tabloda zaten görünür, altta ayrıca yazılmaz
        HolidayDto next = holidayService.findNextHoliday(today)
                .filter(h -> h.date().isAfter(monday.plusDays(4)))
                .orElse(null);

        return new ClinicWeekDto(openNow, status, days, next);
    }

    // "Bugün 08:30'da açılır" / "Yarın ..." / "Pazartesi ..."
    private String nextOpeningText(LocalDateTime now) {
        LocalDate day = now.toLocalDate();
        if (!isWorkday(day) || !now.toLocalTime().isBefore(OPENS)) {
            day = day.plusDays(1);
            while (!isWorkday(day)) {
                day = day.plusDays(1);
            }
        }
        String when;
        if (day.equals(now.toLocalDate())) {
            when = "Bugün";
        } else if (day.equals(now.toLocalDate().plusDays(1))) {
            when = "Yarın";
        } else {
            when = day.getDayOfWeek().getDisplayName(TextStyle.FULL, TR);
        }
        return when + " " + OPENS + "'da açılır";
    }

    private boolean isWorkday(LocalDate date) {
        return !isWeekend(date) && holidayService.findHoliday(date).isEmpty();
    }

    private static boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }
}
