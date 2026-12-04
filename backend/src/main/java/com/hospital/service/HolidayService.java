package com.hospital.service;

import com.hospital.client.NagerDateClient;
import com.hospital.dto.HolidayDto;
import com.hospital.entity.Holiday;
import com.hospital.exception.BusinessException;
import com.hospital.repository.HolidayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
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

    // Ana sayfa: bugünden sonraki ilk resmî tatil. Aralık ayında sıradaki tatil seneye düşebilir,
    // bu yüzden gelecek yılın tatilleri de yüklenir.
    @Transactional
    public Optional<HolidayDto> findNextHoliday(LocalDate today) {
        ensureYearLoaded(today.getYear());
        ensureYearLoaded(today.getYear() + 1);
        return holidayRepository.findFirstByDateGreaterThanEqualOrderByDateAsc(today)
                .map(HolidayDto::from);
    }

    // Verilen gün resmî tatil mi? (yönetici genel bakışı)
    @Transactional
    public Optional<HolidayDto> findHoliday(LocalDate date) {
        ensureYearLoaded(date.getYear());
        return holidayRepository.findByDate(date).map(HolidayDto::from);
    }

    // Yönetici "Nager.Date'ten güncelle" dedi: yılın tatilleri yeniden çekilip eskilerinin yerine yazılır.
    // Önce çekilir; servise ulaşılamazsa hiçbir şey silinmez. Döner: kaydedilen tatil sayısı
    @Transactional
    public int refreshYear(int year) {
        List<NagerDateClient.PublicHoliday> fetched = nagerDateClient.fetchPublicHolidays(year);
        if (fetched.isEmpty()) {
            throw new BusinessException("Nager.Date servisine ulaşılamadı. Mevcut liste korunuyor.");
        }
        holidayRepository.deleteByYear(year);
        return save(year, fetched);
    }

    private void ensureYearLoaded(int year) {
        if (holidayRepository.existsByYear(year)) {
            return;
        }
        save(year, nagerDateClient.fetchPublicHolidays(year));
    }

    private int save(int year, List<NagerDateClient.PublicHoliday> fetched) {
        Set<LocalDate> seen = new HashSet<>(); // aynı güne iki tatil denk gelirse tek kayıt
        for (NagerDateClient.PublicHoliday ph : fetched) {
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
        return seen.size();
    }
}
