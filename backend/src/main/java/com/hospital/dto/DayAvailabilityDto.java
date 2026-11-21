package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Randevu al ekranındaki tarih şeridinde bir gün ve o günün saatleri
public record DayAvailabilityDto(LocalDate date, boolean open, String closedReason, List<SlotDto> slots) {

    public record SlotDto(@JsonFormat(pattern = "HH:mm") LocalTime time, boolean available) {
    }

    public static DayAvailabilityDto closed(LocalDate date, String reason) {
        return new DayAvailabilityDto(date, false, reason, List.of());
    }

    public static DayAvailabilityDto open(LocalDate date, List<SlotDto> slots) {
        return new DayAvailabilityDto(date, true, null, slots);
    }
}
