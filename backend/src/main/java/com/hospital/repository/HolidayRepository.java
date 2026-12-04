package com.hospital.repository;

import com.hospital.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    Optional<Holiday> findByDate(LocalDate date);

    List<Holiday> findByYearOrderByDateAsc(int year);

    List<Holiday> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    boolean existsByYear(int year);

    // Toplu silme: tek bir DELETE sorgusu hemen çalışır (kayıtlar tek tek yüklenip silinmez).
    // Aynı transaction'da aynı tarihler yeniden ekleneceği için önce silmenin bitmiş olması gerekir
    @Modifying
    @Query("DELETE FROM Holiday h WHERE h.year = :year")
    int deleteByYear(@Param("year") int year);

    // Verilen günden itibaren ilk tatil (bugün tatilse bugün)
    Optional<Holiday> findFirstByDateGreaterThanEqualOrderByDateAsc(LocalDate date);
}
