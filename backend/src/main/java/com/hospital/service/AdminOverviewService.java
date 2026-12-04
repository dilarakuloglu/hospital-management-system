package com.hospital.service;

import com.hospital.dto.AdminOverviewDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorLeaveRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AdminOverviewService {

    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorLeaveRepository leaveRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final HolidayService holidayService;

    public AdminOverviewService(DoctorRepository doctorRepository, DoctorScheduleRepository scheduleRepository,
                                DoctorLeaveRepository leaveRepository, AppointmentRepository appointmentRepository,
                                PatientRepository patientRepository, HolidayService holidayService) {
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
        this.leaveRepository = leaveRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.holidayService = holidayService;
    }

    @Transactional
    public AdminOverviewDto getDay(LocalDate date) {
        // Her bilgi tek sorguyla gelir, hekim başına ayrı sorgu atılmaz
        List<Doctor> doctors = doctorRepository.findByUserEnabledTrue();
        Set<Long> workingIds = idsOf(scheduleRepository.findByDayOfWeek(date.getDayOfWeek())
                .stream().map(s -> s.getDoctor().getId()));
        Set<Long> onLeaveIds = idsOf(leaveRepository.findByStartDateLessThanEqualAndEndDateGreaterThanEqual(date, date)
                .stream().map(l -> l.getDoctor().getId()));
        // Hekim id'sine göre gruplanmış randevular
        Map<Long, List<Appointment>> byDoctor = appointmentRepository
                .findByDateAndStatusNot(date, AppointmentStatus.CANCELLED)
                .stream()
                .collect(Collectors.groupingBy(a -> a.getDoctor().getId()));

        // Tabloda: o gün çalışan, izinli olan veya randevusu bulunan aktif hekimler
        List<AdminOverviewDto.DoctorDay> rows = doctors.stream()
                .filter(d -> workingIds.contains(d.getId()) || onLeaveIds.contains(d.getId())
                        || byDoctor.containsKey(d.getId()))
                .sorted(Comparator.comparing((Doctor d) -> d.getDepartment().getName())
                        .thenComparing(d -> d.getUser().getFullName()))
                .map(d -> toRow(d, onLeaveIds.contains(d.getId()), byDoctor.getOrDefault(d.getId(), List.of())))
                .toList();

        long appointmentCount = byDoctor.values().stream().mapToLong(List::size).sum();
        long onLeaveCount = doctors.stream().filter(d -> onLeaveIds.contains(d.getId())).count();

        return new AdminOverviewDto(date, holidayService.findHoliday(date).orElse(null), appointmentCount,
                doctors.size(), patientRepository.count(), onLeaveCount, rows,
                holidayService.findNextHoliday(LocalDate.now()).orElse(null));
    }

    private AdminOverviewDto.DoctorDay toRow(Doctor doctor, boolean onLeave, List<Appointment> appointments) {
        return new AdminOverviewDto.DoctorDay(doctor.getId(), doctor.getDisplayName(),
                doctor.getDepartment().getName(), onLeave, appointments.size(),
                count(appointments, AppointmentStatus.COMPLETED), count(appointments, AppointmentStatus.NO_SHOW));
    }

    private static int count(List<Appointment> appointments, AppointmentStatus status) {
        return (int) appointments.stream().filter(a -> a.getStatus() == status).count();
    }

    private static Set<Long> idsOf(Stream<Long> ids) {
        return ids.collect(Collectors.toSet());
    }
}
