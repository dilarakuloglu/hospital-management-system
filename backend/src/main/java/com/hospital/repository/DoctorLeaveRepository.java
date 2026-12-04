package com.hospital.repository;

import com.hospital.entity.DoctorLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {

    List<DoctorLeave> findByDoctorIdOrderByStartDateDesc(Long doctorId);

    // Yeni izin bir öncekiyle çakışıyor mu? İki aralık, biri diğeri bitmeden başlıyorsa çakışır
    boolean existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long doctorId, LocalDate end,
                                                                               LocalDate start);

    // Verilen günü kapsayan bütün izinler: startDate <= gün <= endDate
    List<DoctorLeave> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate date1, LocalDate date2);

    // JPQL ile yazılmış özel sorgu: verilen tarih hekimin bir izin aralığına düşüyor mu?
    @Query("""
            SELECT COUNT(l) > 0 FROM DoctorLeave l
            WHERE l.doctor.id = :doctorId AND :date BETWEEN l.startDate AND l.endDate
            """)
    boolean isOnLeave(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);
}
