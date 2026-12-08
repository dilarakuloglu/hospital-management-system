package com.hospital.service;

import com.hospital.dto.DayAvailabilityDto;
import com.hospital.dto.DayAvailabilityDto.MyAppointment;
import com.hospital.dto.DayAvailabilityDto.SlotDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.DoctorLeave;
import com.hospital.entity.DoctorSchedule;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.BusinessException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorLeaveRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

// Bir hekimin verilen tarih aralığında gün gün hangi saatlerinin boş olduğunu hesaplar
@Service
public class AvailabilityService {

    private static final int MAX_DAYS_AHEAD = 30;
    private static final int MAX_RANGE_DAYS = 31;
    // Hekimin o gün için takvimi silinmişse eski randevunun süresi bilinmez, 30 dakika sayılır
    private static final int DEFAULT_MINUTES = 30;

    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorLeaveRepository leaveRepository;
    private final AppointmentRepository appointmentRepository;
    private final HolidayService holidayService;

    public AvailabilityService(DoctorRepository doctorRepository,
                               DoctorScheduleRepository scheduleRepository,
                               DoctorLeaveRepository leaveRepository,
                               AppointmentRepository appointmentRepository,
                               HolidayService holidayService) {
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
        this.leaveRepository = leaveRepository;
        this.appointmentRepository = appointmentRepository;
        this.holidayService = holidayService;
    }

    // patientId: takvime bakan hasta (hekim veya yönetici bakıyorsa null). Hastanın başka hekimdeki
    // randevularıyla çakışan saatler kapalı gösterilir.
    // readOnly değil: tatiller ilk kez istenirse HolidayService veritabanına yazar
    @Transactional
    public List<DayAvailabilityDto> getAvailability(Long doctorId, LocalDate from, LocalDate to, Long patientId) {
        // Pasif hekime randevu verilmez: yokmuş gibi davranılır
        if (doctorRepository.findById(doctorId).filter(d -> d.getUser().isEnabled()).isEmpty()) {
            throw NotFoundException.of("Hekim", doctorId);
        }
        if (to.isBefore(from)) {
            throw new BusinessException("Bitiş tarihi başlangıç tarihinden önce olamaz");
        }
        if (ChronoUnit.DAYS.between(from, to) >= MAX_RANGE_DAYS) {
            throw new BusinessException("En fazla " + MAX_RANGE_DAYS + " günlük aralık sorgulanabilir");
        }

        // Aralığın tüm verisi baştan çekilir, günler dolaşılırken veritabanına tekrar gidilmez
        Map<DayOfWeek, DoctorSchedule> schedules = scheduleRepository.findByDoctorIdOrderByDayOfWeekAsc(doctorId)
                .stream()
                .collect(Collectors.toMap(DoctorSchedule::getDayOfWeek, Function.identity()));
        List<DoctorLeave> leaves = leaveRepository.findByDoctorIdOrderByStartDateDesc(doctorId);
        Map<LocalDate, String> holidays = holidaysBetween(from, to);
        Map<LocalDate, Set<LocalTime>> bookedTimes = appointmentRepository
                .findByDoctorIdAndDateBetweenAndStatus(doctorId, from, to, AppointmentStatus.ACTIVE)
                .stream()
                .collect(Collectors.groupingBy(Appointment::getDate,
                        Collectors.mapping(Appointment::getTime, Collectors.toSet())));
        Map<LocalDate, List<Appointment>> patientAppointments = patientId == null ? Map.of()
                : appointmentRepository.findByPatientIdAndDateBetweenAndStatus(patientId, from, to,
                                AppointmentStatus.ACTIVE)
                        .stream()
                        .collect(Collectors.groupingBy(Appointment::getDate));

        LocalDateTime now = LocalDateTime.now();
        List<DayAvailabilityDto> days = new ArrayList<>();
        for (LocalDate date : from.datesUntil(to.plusDays(1)).toList()) {
            DoctorSchedule schedule = schedules.get(date.getDayOfWeek());
            String reason = closedReason(date, now.toLocalDate(), holidays, leaves, schedule);
            if (reason != null) {
                days.add(DayAvailabilityDto.closed(date, reason));
            } else {
                Set<LocalTime> booked = bookedTimes.getOrDefault(date, Set.of());
                List<Appointment> mine = patientAppointments.getOrDefault(date, List.of());
                days.add(DayAvailabilityDto.open(date, slots(schedule, date, booked, busyTimes(mine), now),
                        mine.stream().map(AvailabilityService::toMyAppointment).toList()));
            }
        }
        return days;
    }

    // Gün kapalıysa nedenini, açıksa null döner
    private String closedReason(LocalDate date, LocalDate today, Map<LocalDate, String> holidays,
                                List<DoctorLeave> leaves, DoctorSchedule schedule) {
        if (date.isBefore(today)) {
            return "Geçmiş";
        }
        if (date.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            return "Randevuya kapalı";
        }
        if (holidays.containsKey(date)) {
            return holidays.get(date);
        }
        if (leaves.stream().anyMatch(leave -> leave.covers(date))) {
            return "İzinli";
        }
        if (schedule == null) {
            return "Çalışmıyor";
        }
        return null;
    }

    private List<SlotDto> slots(DoctorSchedule schedule, LocalDate date, Set<LocalTime> booked, List<Busy> busy,
                                LocalDateTime now) {
        List<SlotDto> slots = new ArrayList<>();
        int minutes = schedule.getSlotMinutes();
        LocalTime time = schedule.getStartTime();
        while (!time.plusMinutes(minutes).isAfter(schedule.getEndTime())) {
            LocalTime start = time;
            boolean past = LocalDateTime.of(date, start).isBefore(now);
            boolean patientBusy = busy.stream().anyMatch(b -> overlaps(start, minutes, b.start(), b.minutes()));
            slots.add(new SlotDto(start, !past && !booked.contains(start) && !patientBusy));
            time = time.plusMinutes(minutes);
        }
        return slots;
    }

    // Randevu kaydedilirken: hastanın bu hekimdeki bu saatle çakışan başka bir randevusu var mı
    @Transactional(readOnly = true)
    public Optional<Appointment> findPatientConflict(Long patientId, Long doctorId, LocalDate date, LocalTime time) {
        int minutes = slotMinutes(doctorId, date);
        return appointmentRepository.findByPatientIdAndDateBetweenAndStatus(patientId, date, date,
                        AppointmentStatus.ACTIVE)
                .stream()
                .filter(a -> overlaps(time, minutes, a.getTime(), slotMinutes(a.getDoctor().getId(), date)))
                .findFirst();
    }

    // [aStart, aStart + aMinutes) ile [bStart, bStart + bMinutes) üst üste biniyor mu.
    // Örnek: 10:00 (30 dk) ile 10:15 (15 dk) çakışır; 10:00 (30 dk) ile 10:30 çakışmaz
    static boolean overlaps(LocalTime aStart, int aMinutes, LocalTime bStart, int bMinutes) {
        return aStart.isBefore(bStart.plusMinutes(bMinutes)) && bStart.isBefore(aStart.plusMinutes(aMinutes));
    }

    // Hastanın randevuları başlangıç saati ve süresiyle; süre o hekimin o günkü randevu süresidir
    private List<Busy> busyTimes(List<Appointment> appointments) {
        return appointments.stream()
                .map(a -> new Busy(a.getTime(), slotMinutes(a.getDoctor().getId(), a.getDate())))
                .toList();
    }

    private int slotMinutes(Long doctorId, LocalDate date) {
        return scheduleRepository.findByDoctorIdAndDayOfWeek(doctorId, date.getDayOfWeek())
                .map(DoctorSchedule::getSlotMinutes)
                .orElse(DEFAULT_MINUTES);
    }

    private static MyAppointment toMyAppointment(Appointment a) {
        return new MyAppointment(a.getTime(), a.getDoctor().getDisplayName(), a.getDoctor().getDepartment().getName());
    }

    private record Busy(LocalTime start, int minutes) {
    }

    // Aralık yılbaşını aşabilir (ör. 28 Aralık - 3 Ocak), bu yüzden her iki yılın tatilleri alınır
    private Map<LocalDate, String> holidaysBetween(LocalDate from, LocalDate to) {
        Map<LocalDate, String> holidays = new HashMap<>();
        for (int year = from.getYear(); year <= to.getYear(); year++) {
            holidayService.getHolidays(year).forEach(h -> holidays.put(h.date(), h.localName()));
        }
        return holidays;
    }
}
