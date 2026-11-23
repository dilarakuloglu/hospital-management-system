package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.entity.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Hastanın tüm randevuları (en yeni önce). */
    @EntityGraph(attributePaths = {"doctor", "doctor.user", "doctor.department", "medicalRecord", "review"})
    List<Appointment> findByPatientIdOrderByDateDescTimeDesc(Long patientId);

    /** Hekimin belirli bir gündeki randevu listesi. */
    @EntityGraph(attributePaths = {"patient", "patient.user", "medicalRecord"})
    List<Appointment> findByDoctorIdAndDateOrderByTimeAsc(Long doctorId, LocalDate date);

    /** Boş saat hesabı için: o gün dolu olan (iptal edilmemiş) randevular. */
    List<Appointment> findByDoctorIdAndDateAndStatusIn(Long doctorId, LocalDate date,
                                                       Collection<AppointmentStatus> statuses);

    // Müsaitlik hesabı için: bir tarih aralığındaki dolu randevular tek sorguda
    List<Appointment> findByDoctorIdAndDateBetweenAndStatus(Long doctorId, LocalDate from, LocalDate to,
                                                            AppointmentStatus status);

    /** Aynı saate çift randevu engeli. */
    boolean existsByDoctorIdAndDateAndTimeAndStatus(Long doctorId, LocalDate date, LocalTime time,
                                                    AppointmentStatus status);

    /** Bir hastanın aynı hekime aynı gün ikinci aktif randevusunu engellemek için. */
    boolean existsByPatientIdAndDoctorIdAndDateAndStatus(Long patientId, Long doctorId, LocalDate date,
                                                         AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    // Profilim özeti için
    long countByPatientIdAndStatus(Long patientId, AppointmentStatus status);

    // Saati henüz gelmemiş aktif randevular (bugünün geçmiş saatleri sayılmaz)
    @Query("""
            SELECT COUNT(a) FROM Appointment a
            WHERE a.patient.id = :patientId AND a.status = :status
              AND (a.date > :today OR (a.date = :today AND a.time > :now))
            """)
    long countUpcoming(@Param("patientId") Long patientId, @Param("status") AppointmentStatus status,
                       @Param("today") LocalDate today, @Param("now") LocalTime now);
}
