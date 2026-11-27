package com.hospital.config;

import com.hospital.entity.enums.AppointmentStatus;

import java.time.LocalTime;
import java.util.List;

// seed/sample-visits.json dosyasının Java karşılığı
public record SampleVisitSeed(String doctorEmail, List<Visit> visits) {

    // day: hekimin çalışma günlerine göre sıra. 0 = ilk açılış gününden sonraki ilk çalışma günü,
    // 1 = ondan sonraki, -1 = ilk açılıştan önceki son çalışma günü
    public record Visit(String patientEmail, int day, LocalTime time, String complaint,
                        AppointmentStatus status, Record record, Review review) {
    }

    public record Record(String diagnosis, String findings, String treatment) {
    }

    public record Review(int rating, String comment) {
    }
}
