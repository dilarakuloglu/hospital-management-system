package com.hospital.service;

import com.hospital.client.NagerDateClient;
import com.hospital.dto.HolidayDto;
import com.hospital.entity.Holiday;
import com.hospital.repository.HolidayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Tatiller ilk istendiğinde Nager.Date'ten çekilip veritabanına kaydedilir, sonra oradan okunur
@Service
public class HolidayService {

    private final HolidayRepository holidayRepository;
    private final NagerDateClient nagerDateClient;

    public HolidayService(HolidayRepository holidayRepository, NagerDateClient nagerDateClient) {
        this.holidayRepository = holidayRepository;
        this.nagerDateClient = nagerDateClient;
    }

    @Transactional
    public List<HolidayDto> getHolidays(int year) {
        ensureYearLoaded(year);
        return holidayRepository.findByYearOrderByDateAsc(year)
                .stream()
                .map(HolidayDto::from)
                .toList();
    }

    private void ensureYearLoaded(int year) {
        if (holidayRepository.existsByYear(year)) {
            return;
        }
        Set<LocalDate> seen = new HashSet<>(); // aynı güne iki tatil denk gelirse tek kayıt
        for (NagerDateClient.PublicHoliday ph : nagerDateClient.fetchPublicHolidays(year)) {
            if (!seen.add(ph.date())) {
                continue;
            }
            Holiday holiday = new Holiday();
            holiday.setDate(ph.date());
            holiday.setLocalName(ph.localName());
            holiday.setName(ph.name());
            holiday.setYear(year);
            holidayRepository.save(holiday);
        }
    }
}
