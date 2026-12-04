package com.hospital.dto;

import java.time.LocalDate;
import java.util.List;

// Yönetici paneli "Genel bakış" sayfasının bütün verisi
public record AdminOverviewDto(LocalDate date, HolidayDto holiday, long appointmentCount, long activeDoctorCount,
                               long patientCount, long onLeaveCount, List<DoctorDay> doctors,
                               HolidayDto nextHoliday) {

    // Tablodaki bir satır: hekimin o günkü randevu sayıları
    public record DoctorDay(Long doctorId, String doctorName, String departmentName, boolean onLeave,
                            int total, int completed, int noShow) {
    }
}
