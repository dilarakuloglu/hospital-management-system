package com.hospital.repository;

// Puan özeti sorgusunun her satırı (Spring Data projection)
public interface DoctorRatingSummary {

    Long getDoctorId();

    Double getAverageRating();

    Long getReviewCount();
}
