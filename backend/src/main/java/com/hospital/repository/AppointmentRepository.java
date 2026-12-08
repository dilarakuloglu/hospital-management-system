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
    @EntityGraph(attributePaths = {"doctor", "doctor.user", "doctor.department", "medicalRecord"})
    List<Appointment> findByPatientIdOrderByDateDescTimeDesc(Long patientId);

    // Hekimin günlük listesi: iptal edilenler hariç, saate göre sıralı
    @EntityGraph(attributePaths = {"patient", "patient.user", "medicalRecord"})
    List<Appointment> findByDoctorIdAndDateAndStatusNotOrderByTimeAsc(Long doctorId, LocalDate date,
                                                                     AppointmentStatus status);

    /** Boş saat hesabı için: o gün dolu olan (iptal edilmemiş) randevular. */
    List<Appointment> findByDoctorIdAndDateAndStatusIn(Long doctorId, LocalDate date,
                                                       Collection<AppointmentStatus> statuses);

    // Müsaitlik hesabı için: bir tarih aralığındaki dolu randevular tek sorguda
    List<Appointment> findByDoctorIdAndDateBetweenAndStatus(Long doctorId, LocalDate from, LocalDate to,
                                                            AppointmentStatus status);

    // Hastanın bir tarih aralığındaki aktif randevuları: başka hekimle aynı saate randevu almasın diye
    @EntityGraph(attributePaths = {"doctor", "doctor.user", "doctor.department"})
    List<Appointment> findByPatientIdAndDateBetweenAndStatus(Long patientId, LocalDate from, LocalDate to,
                                                             AppointmentStatus status);

    /** Aynı saate çift randevu engeli. */
    boolean existsByDoctorIdAndDateAndTimeAndStatus(Long doctorId, LocalDate date, LocalTime time,
                                                    AppointmentStatus status);

    /** Bir hastanın aynı hekime aynı gün ikinci aktif randevusunu engellemek için. */
    boolean existsByPatientIdAndDoctorIdAndDateAndStatus(Long patientId, Long doctorId, LocalDate date,
                                                         AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    // Hekimin bugünden itibaren belli durumdaki randevuları (yönetici: iptal edilecekleri bulmak için)
    List<Appointment> findByDoctorIdAndStatusAndDateGreaterThanEqual(Long doctorId, AppointmentStatus status,
                                                                     LocalDate date);

    // Yönetici tatiller sayfası: tatil günlerine düşen aktif randevular
    List<Appointment> findByDateInAndStatus(Collection<LocalDate> dates, AppointmentStatus status);

    // Yönetici genel bakışı: o günün iptal edilmemiş bütün randevuları
    List<Appointment> findByDateAndStatusNot(LocalDate date, AppointmentStatus status);

    // Hasta başına yaklaşan aktif randevu sayısı: [hasta id, sayı] satırları
    @Query("select a.patient.id, count(a) from Appointment a where a.status = :status and a.date >= :from group by a.patient.id")
    List<Object[]> countByPatientFrom(@Param("status") AppointmentStatus status, @Param("from") LocalDate from);
}
