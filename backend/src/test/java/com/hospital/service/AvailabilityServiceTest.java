package com.hospital.service;

import com.hospital.dto.DayAvailabilityDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.DoctorSchedule;
import com.hospital.entity.User;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorLeaveRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Hasta aynı saatte iki hekimde olamaz. Veritabanı yok: repository'ler sahte (mock).
// Kardiyolog 30 dk'lık, dermatolog 15 dk'lık randevu veriyor; hastanın 10:15'te dermatolojide randevusu var
class AvailabilityServiceTest {

    private static final long PATIENT_ID = 5L;
    private final LocalDate date = LocalDate.now().plusDays(7);

    private AvailabilityService service;

    @BeforeEach
    void setUp() {
        Doctor cardiologist = doctor(1L, "Kardiyoloji");
        Doctor dermatologist = doctor(2L, "Dermatoloji");

        DoctorRepository doctors = mock(DoctorRepository.class);
        when(doctors.findById(1L)).thenReturn(Optional.of(cardiologist));

        DoctorScheduleRepository schedules = mock(DoctorScheduleRepository.class);
        DoctorSchedule cardioDay = schedule(cardiologist, 30);
        when(schedules.findByDoctorIdOrderByDayOfWeekAsc(1L)).thenReturn(List.of(cardioDay));
        when(schedules.findByDoctorIdAndDayOfWeek(1L, date.getDayOfWeek())).thenReturn(Optional.of(cardioDay));
        when(schedules.findByDoctorIdAndDayOfWeek(2L, date.getDayOfWeek()))
                .thenReturn(Optional.of(schedule(dermatologist, 15)));

        Appointment other = new Appointment();
        other.setDoctor(dermatologist);
        other.setDate(date);
        other.setTime(LocalTime.of(10, 15));

        AppointmentRepository appointments = mock(AppointmentRepository.class);
        when(appointments.findByPatientIdAndDateBetweenAndStatus(PATIENT_ID, date, date, AppointmentStatus.ACTIVE))
                .thenReturn(List.of(other));

        HolidayService holidays = mock(HolidayService.class);
        when(holidays.getHolidays(anyInt())).thenReturn(List.of());

        service = new AvailabilityService(doctors, schedules, mock(DoctorLeaveRepository.class), appointments,
                holidays);
    }

    @Test
    void overlapUsesBothDurations() {
        LocalTime ten = LocalTime.of(10, 0);
        assertThat(AvailabilityService.overlaps(ten, 30, LocalTime.of(10, 15), 15)).isTrue();
        assertThat(AvailabilityService.overlaps(ten, 30, LocalTime.of(10, 30), 15)).isFalse(); // uç uca: çakışmaz
        assertThat(AvailabilityService.overlaps(ten, 15, LocalTime.of(9, 45), 15)).isFalse();
    }

    @Test
    void slotsOverlappingPatientsOtherAppointmentAreClosed() {
        DayAvailabilityDto day = service.getAvailability(1L, date, date, PATIENT_ID).get(0);
        Map<LocalTime, Boolean> slots = day.slots().stream()
                .collect(Collectors.toMap(DayAvailabilityDto.SlotDto::time, DayAvailabilityDto.SlotDto::available));

        assertThat(slots.get(LocalTime.of(9, 30))).isTrue();
        assertThat(slots.get(LocalTime.of(10, 0))).isFalse(); // 10:00-10:30, dermatoloji 10:15'te
        assertThat(slots.get(LocalTime.of(10, 30))).isTrue();
        assertThat(day.myAppointments()).extracting(DayAvailabilityDto.MyAppointment::departmentName)
                .containsExactly("Dermatoloji");
    }

    @Test
    void doctorOrAdminSeesAllSlots() {
        DayAvailabilityDto day = service.getAvailability(1L, date, date, null).get(0);
        assertThat(day.slots()).allMatch(DayAvailabilityDto.SlotDto::available);
    }

    @Test
    void bookingFindsTheConflict() {
        assertThat(service.findPatientConflict(PATIENT_ID, 1L, date, LocalTime.of(10, 0))).isPresent();
        assertThat(service.findPatientConflict(PATIENT_ID, 1L, date, LocalTime.of(10, 30))).isEmpty();
    }

    private static Doctor doctor(long id, String departmentName) {
        User user = new User();
        user.setFirstName("Ad");
        user.setLastName("Soyad");
        Department department = new Department();
        department.setName(departmentName);
        Doctor doctor = new Doctor();
        doctor.setId(id);
        doctor.setTitle("Dr.");
        doctor.setUser(user);
        doctor.setDepartment(department);
        return doctor;
    }

    private DoctorSchedule schedule(Doctor doctor, int minutes) {
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctor(doctor);
        schedule.setDayOfWeek(date.getDayOfWeek());
        schedule.setStartTime(LocalTime.of(9, 0));
        schedule.setEndTime(LocalTime.of(12, 0));
        schedule.setSlotMinutes(minutes);
        return schedule;
    }
}
