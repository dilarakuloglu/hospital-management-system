package com.hospital.service;

import com.hospital.dto.admin.AdminHolidaysDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Holiday;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.HolidayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AdminHolidayService {

    private final HolidayService holidayService;
    private final HolidayRepository holidayRepository;
    private final AppointmentRepository appointmentRepository;

    public AdminHolidayService(HolidayService holidayService, HolidayRepository holidayRepository,
                               AppointmentRepository appointmentRepository) {
        this.holidayService = holidayService;
        this.holidayRepository = holidayRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public AdminHolidaysDto getYear(int year) {
        holidayService.getHolidays(year); // yıl veritabanında yoksa Nager.Date'ten yüklenir
        List<Holiday> holidays = holidayRepository.findByYearOrderByDateAsc(year);

        // Tatil günlerindeki aktif randevular tek sorguda, güne göre sayılır
        Map<LocalDate, Long> counts = appointmentRepository
                .findByDateInAndStatus(holidays.stream().map(Holiday::getDate).toList(), AppointmentStatus.ACTIVE)
                .stream()
                .collect(Collectors.groupingBy(Appointment::getDate, Collectors.counting()));

        LocalDate today = LocalDate.now();
        List<AdminHolidaysDto.Row> rows = holidays.stream()
                .map(h -> new AdminHolidaysDto.Row(h.getDate(), h.getCleanName(), h.isTentative(),
                        counts.getOrDefault(h.getDate(), 0L).intValue(), h.getDate().isBefore(today)))
                .toList();
        LocalDateTime lastFetchedAt = holidays.stream()
                .map(Holiday::getFetchedAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        return new AdminHolidaysDto(year, lastFetchedAt, rows);
    }
}
