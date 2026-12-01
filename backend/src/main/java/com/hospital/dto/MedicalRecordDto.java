package com.hospital.dto;

import com.hospital.entity.MedicalRecord;

// Hastanın gördüğü muayene sonucu (sadece okunur)
public record MedicalRecordDto(String diagnosis, String findings, String treatment) {

    public static MedicalRecordDto from(MedicalRecord record) {
        return new MedicalRecordDto(record.getDiagnosis(), record.getFindings(), record.getTreatment());
    }
}
