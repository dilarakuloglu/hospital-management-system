package com.hospital.repository;

import com.hospital.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    Optional<Holiday> findByDate(LocalDate date);

    List<Holiday> findByYearOrderByDateAsc(int year);

    List<Holiday> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    boolean existsByYear(int year);

    // Verilen günden itibaren ilk tatil (bugün tatilse bugün)
    Optional<Holiday> findFirstByDateGreaterThanEqualOrderByDateAsc(LocalDate date);
}
