package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Randevu al ekranındaki tarih şeridinde bir gün ve o günün saatleri.
// myAppointments: hastanın o gün başka hekimlerdeki randevuları; bunlarla çakışan saatler kapalı gelir
public record DayAvailabilityDto(LocalDate date, boolean open, String closedReason, List<SlotDto> slots,
                                 List<MyAppointment> myAppointments) {

    public record SlotDto(@JsonFormat(pattern = "HH:mm") LocalTime time, boolean available) {
    }

    public record MyAppointment(@JsonFormat(pattern = "HH:mm") LocalTime time, String doctorName,
                                String departmentName) {
    }

    public static DayAvailabilityDto closed(LocalDate date, String reason) {
        return new DayAvailabilityDto(date, false, reason, List.of(), List.of());
    }

    public static DayAvailabilityDto open(LocalDate date, List<SlotDto> slots, List<MyAppointment> myAppointments) {
        return new DayAvailabilityDto(date, true, null, slots, myAppointments);
    }
}
