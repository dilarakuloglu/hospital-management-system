package com.hospital.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.entity.Appointment;
import com.hospital.entity.enums.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Randevularım ekranının iki bölümü: yaklaşan ve geçmiş randevular
public record MyAppointmentsDto(List<Item> upcoming, List<Item> past) {

    // Ekrandaki bir randevu kartı. hasRecord: "Muayene sonucu" düğmesi gösterilsin mi?
    public record Item(Long id, LocalDate date, @JsonFormat(pattern = "HH:mm") LocalTime time,
                       String doctorName, String departmentName, String roomNumber, String complaint,
                       AppointmentStatus status, boolean cancellable, boolean hasRecord) {

        public static Item from(Appointment appointment, boolean cancellable) {
            return new Item(
                    appointment.getId(),
                    appointment.getDate(),
                    appointment.getTime(),
                    appointment.getDoctor().getDisplayName(),
                    appointment.getDoctor().getDepartment().getName(),
                    appointment.getDoctor().getRoomNumber(),
                    appointment.getComplaint(),
                    appointment.getStatus(),
                    cancellable,
                    appointment.getMedicalRecord() != null);
        }
    }
}
