package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.entity.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;

// Randevu oluşturulunca ekrandaki onay mesajı için
public record AppointmentConfirmationDto(Long id, String doctorName, String departmentName, String roomNumber,
                                         LocalDate date, @JsonFormat(pattern = "HH:mm") LocalTime time) {

    public static AppointmentConfirmationDto from(Appointment appointment) {
        return new AppointmentConfirmationDto(
                appointment.getId(),
                appointment.getDoctor().getDisplayName(),
                appointment.getDoctor().getDepartment().getName(),
                appointment.getDoctor().getRoomNumber(),
                appointment.getDate(),
                appointment.getTime());
    }
}
