package com.hospital.repository;

import com.hospital.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Değerlendirmelerim: muayene tarihi en yeni olan önce
    @EntityGraph(attributePaths = {"appointment", "appointment.patient", "appointment.patient.user"})
    List<Review> findByAppointmentDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(Long doctorId);

    /** Hekimin ortalama puanı (hiç yorum yoksa null döner). */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.appointment.doctor.id = :doctorId")
    Double averageRatingForDoctor(@Param("doctorId") Long doctorId);

    // Bir bölümdeki hekimlerin ortalama puanı ve değerlendirme sayısı, tek sorguda
    @Query("""
            SELECT r.appointment.doctor.id AS doctorId,
                   AVG(r.rating)           AS averageRating,
                   COUNT(r)                AS reviewCount
            FROM Review r
            WHERE r.appointment.doctor.department.id = :departmentId
            GROUP BY r.appointment.doctor.id
            """)
    List<DoctorRatingSummary> ratingSummariesForDepartment(@Param("departmentId") Long departmentId);
}
