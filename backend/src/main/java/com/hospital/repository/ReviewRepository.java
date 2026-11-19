package com.hospital.repository;

import com.hospital.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {"appointment", "appointment.patient", "appointment.patient.user"})
    List<Review> findByAppointmentDoctorIdOrderByCreatedAtDesc(Long doctorId);

    /** Hekimin ortalama puanı (hiç yorum yoksa null döner). */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.appointment.doctor.id = :doctorId")
    Double averageRatingForDoctor(@Param("doctorId") Long doctorId);
}
