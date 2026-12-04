package com.hospital.service;

import com.hospital.dto.admin.AdminDoctorDetail;
import com.hospital.dto.admin.AdminDoctorRow;
import com.hospital.dto.admin.DoctorForm;
import com.hospital.dto.admin.LeaveForm;
import com.hospital.dto.admin.NewDoctorForm;
import com.hospital.dto.admin.ScheduleRow;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.DoctorLeave;
import com.hospital.entity.DoctorSchedule;
import com.hospital.entity.User;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Role;
import com.hospital.exception.ConfirmationRequiredException;
import com.hospital.exception.FieldException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorLeaveRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminDoctorService {

    // Poliklinik hafta içi açık (footer'daki çalışma saatleri)
    private static final List<DayOfWeek> WEEKDAYS = List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
    private static final LocalTime OPENS = LocalTime.of(8, 30);
    private static final LocalTime CLOSES = LocalTime.of(17, 0);
    private static final Locale TR = Locale.forLanguageTag("tr");

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorLeaveRepository leaveRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminDoctorService(DoctorRepository doctorRepository, DepartmentRepository departmentRepository,
                              DoctorLeaveRepository leaveRepository, AppointmentRepository appointmentRepository,
                              UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRepository = leaveRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---- Liste ----

    @Transactional(readOnly = true)
    public List<AdminDoctorRow> list() {
        return doctorRepository.findAllByOrderByIdAsc().stream()
                .sorted(Comparator.comparing((Doctor d) -> d.getDepartment().getName())
                        .thenComparing(d -> d.getUser().getFullName()))
                .map(d -> new AdminDoctorRow(d.getId(), d.getDisplayName(), d.getDepartment().getName(),
                        d.getRoomNumber(), workingDays(d.getSchedules()), d.getUser().isEnabled()))
                .toList();
    }

    // "Pzt, Çar, Cum"; beş günün hepsiyse "Pzt – Cum"
    private static String workingDays(List<DoctorSchedule> schedules) {
        if (schedules.isEmpty()) {
            return "Takvim yok";
        }
        if (schedules.size() == WEEKDAYS.size()) {
            return "Pzt – Cum";
        }
        return schedules.stream()
                .map(DoctorSchedule::getDayOfWeek)
                .sorted()
                .map(day -> day.getDisplayName(TextStyle.SHORT, TR))
                .collect(Collectors.joining(", "));
    }

    // ---- Yeni hekim ----

    // Boş form: hafta içi 09:00 – 17:00 işaretli, randevu süresi 15 dk
    public NewDoctorForm newForm() {
        NewDoctorForm form = new NewDoctorForm();
        form.setSlotMinutes(15);
        for (DayOfWeek day : WEEKDAYS) {
            form.getSchedule().add(new ScheduleRow(day, true, LocalTime.of(9, 0), LocalTime.of(17, 0)));
        }
        return form;
    }

    @Transactional
    public Long create(NewDoctorForm form) {
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new FieldException("email", "Bu e-posta adresiyle kayıtlı bir hesap var");
        }
        checkSchedule(form);

        User user = new User();
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setRole(Role.DOCTOR);
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        applyForm(doctor, form);
        return doctorRepository.save(doctor).getId(); // takvim cascade ile birlikte kaydedilir
    }

    // ---- Hekim detayı ----

    @Transactional(readOnly = true)
    public AdminDoctorDetail detail(Long id) {
        Doctor doctor = find(id);
        LocalDate today = LocalDate.now();
        List<AdminDoctorDetail.Leave> leaves = leaveRepository.findByDoctorIdOrderByStartDateDesc(id).stream()
                .map(l -> new AdminDoctorDetail.Leave(l.getId(), l.getStartDate(), l.getEndDate(), l.getReason(),
                        l.getEndDate().isBefore(today)))
                .toList();
        return new AdminDoctorDetail(doctor.getId(), doctor.getDisplayName(), doctor.getUser().getEmail(),
                doctor.getDepartment().getName(), doctor.getUser().isEnabled(), futureActive(id).size(), leaves);
    }

    // Düzenleme formu, hekimin şu anki bilgileriyle dolu
    @Transactional(readOnly = true)
    public DoctorForm editForm(Long id) {
        Doctor doctor = find(id);
        Map<DayOfWeek, DoctorSchedule> byDay = byDay(doctor.getSchedules());
        DoctorForm form = new DoctorForm();
        form.setTitle(doctor.getTitle());
        form.setDepartmentId(doctor.getDepartment().getId());
        form.setRoomNumber(doctor.getRoomNumber());
        form.setSlotMinutes(doctor.getSchedules().isEmpty() ? 15 : doctor.getSchedules().get(0).getSlotMinutes());
        for (DayOfWeek day : WEEKDAYS) {
            DoctorSchedule s = byDay.get(day);
            form.getSchedule().add(s == null
                    ? new ScheduleRow(day, false, LocalTime.of(9, 0), LocalTime.of(17, 0))
                    : new ScheduleRow(day, true, s.getStartTime(), s.getEndTime()));
        }
        return form;
    }

    // Döner: iptal edilen randevu sayısı
    @Transactional
    public int update(Long id, DoctorForm form) {
        Doctor doctor = find(id);
        checkSchedule(form);
        // Yeni takvime sığmayan gelecek randevular (gün kalktı veya saat aralığın dışında kaldı)
        List<Appointment> conflicts = futureActive(id).stream()
                .filter(a -> !fits(form, a))
                .toList();
        cancelAfterConfirm(conflicts, form.isConfirm());
        applyForm(doctor, form);
        return conflicts.size();
    }

    // ---- İzinler ----

    @Transactional
    public int addLeave(Long doctorId, LeaveForm form) {
        find(doctorId);
        if (form.getStartDate().isBefore(LocalDate.now())) {
            throw new FieldException("startDate", "Geçmiş bir tarihe izin eklenemez");
        }
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new FieldException("endDate", "Bitiş tarihi başlangıçtan önce olamaz");
        }
        if (leaveRepository.existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                doctorId, form.getEndDate(), form.getStartDate())) {
            throw new FieldException("startDate", "Bu tarihler hekimin başka bir izniyle çakışıyor");
        }
        List<Appointment> conflicts = futureActive(doctorId).stream()
                .filter(a -> !a.getDate().isBefore(form.getStartDate()) && !a.getDate().isAfter(form.getEndDate()))
                .toList();
        cancelAfterConfirm(conflicts, form.isConfirm());

        DoctorLeave leave = new DoctorLeave();
        leave.setDoctor(doctorRepository.getReferenceById(doctorId));
        leave.setStartDate(form.getStartDate());
        leave.setEndDate(form.getEndDate());
        leave.setReason(form.getReason() == null || form.getReason().isBlank() ? null : form.getReason().trim());
        leaveRepository.save(leave);
        return conflicts.size();
    }

    // İzin silinince o günler yeniden randevuya açılır (iptal edilen randevular geri gelmez)
    @Transactional
    public void deleteLeave(Long doctorId, Long leaveId) {
        DoctorLeave leave = leaveRepository.findById(leaveId)
                .filter(l -> l.getDoctor().getId().equals(doctorId))
                .orElseThrow(() -> NotFoundException.of("İzin", leaveId));
        leaveRepository.delete(leave);
    }

    // ---- Aktif / pasif ----

    // Pasif hekim giriş yapamaz, listelerde görünmez; gelecek randevuları iptal edilir.
    // Onay sayfada tarayıcının confirm() penceresiyle alınır. Döner: iptal edilen randevu sayısı
    @Transactional
    public int setEnabled(Long id, boolean enabled) {
        Doctor doctor = find(id);
        doctor.getUser().setEnabled(enabled);
        if (enabled) {
            return 0;
        }
        List<Appointment> future = futureActive(id);
        future.forEach(a -> a.setStatus(AppointmentStatus.CANCELLED));
        return future.size();
    }

    // ---- Yardımcılar ----

    private Doctor find(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> NotFoundException.of("Hekim", id));
    }

    // Formdaki unvan, bölüm, oda ve takvimi hekime yazar
    private void applyForm(Doctor doctor, DoctorForm form) {
        Department department = departmentRepository.findById(form.getDepartmentId())
                .orElseThrow(() -> new FieldException("departmentId", "Bölüm seçin"));
        doctor.setTitle(form.getTitle());
        doctor.setDepartment(department);
        doctor.setRoomNumber(form.getRoomNumber());

        // Var olan satır güncellenir, yeni gün eklenir, kalkan gün silinir (orphanRemoval).
        // Hepsini silip yeniden eklemek "aynı hekim + gün" benzersizlik kuralına takılabilirdi
        Map<DayOfWeek, DoctorSchedule> existing = byDay(doctor.getSchedules());
        for (ScheduleRow row : form.getSchedule()) {
            DoctorSchedule s = existing.get(row.getDay());
            if (!row.isWorking()) {
                if (s != null) {
                    doctor.getSchedules().remove(s);
                }
                continue;
            }
            if (s == null) {
                s = new DoctorSchedule();
                s.setDoctor(doctor);
                s.setDayOfWeek(row.getDay());
                doctor.getSchedules().add(s);
            }
            s.setStartTime(row.getStart());
            s.setEndTime(row.getEnd());
            s.setSlotMinutes(form.getSlotMinutes());
        }
    }

    // Takvim kuralları. Hata o satırın "Başlangıç" alanının altında gösterilir
    private void checkSchedule(DoctorForm form) {
        List<ScheduleRow> rows = form.getSchedule();
        if (rows.stream().noneMatch(ScheduleRow::isWorking)) {
            throw new FieldException("schedule", "En az bir çalışma günü seçin");
        }
        for (int i = 0; i < rows.size(); i++) {
            ScheduleRow row = rows.get(i);
            String field = "schedule[" + i + "].start";
            if (!WEEKDAYS.contains(row.getDay())) {
                throw new FieldException("schedule", "Geçersiz gün");
            }
            if (!row.isWorking()) {
                continue;
            }
            if (row.getStart() == null || row.getEnd() == null) {
                throw new FieldException(field, "Başlangıç ve bitiş saati girin");
            }
            if (row.getStart().isBefore(OPENS) || row.getEnd().isAfter(CLOSES)) {
                throw new FieldException(field, "Saatler 08:30 – 17:00 arasında olmalı");
            }
            if (row.getStart().plusMinutes(form.getSlotMinutes()).isAfter(row.getEnd())) {
                throw new FieldException(field, "Bitiş, başlangıçtan en az bir randevu süresi sonra olmalı");
            }
        }
    }

    // Randevu yeni takvime sığıyor mu: o gün çalışıyor ve randevu çalışma saatleri içinde bitiyor
    private static boolean fits(DoctorForm form, Appointment a) {
        return form.getSchedule().stream()
                .filter(row -> row.isWorking() && row.getDay() == a.getDate().getDayOfWeek())
                .anyMatch(row -> !a.getTime().isBefore(row.getStart())
                        && !a.getTime().plusMinutes(form.getSlotMinutes()).isAfter(row.getEnd()));
    }

    // Henüz saati gelmemiş aktif randevular
    private List<Appointment> futureActive(Long doctorId) {
        LocalDateTime now = LocalDateTime.now();
        return appointmentRepository
                .findByDoctorIdAndStatusAndDateGreaterThanEqual(doctorId, AppointmentStatus.ACTIVE, now.toLocalDate())
                .stream()
                .filter(a -> a.getDate().isAfter(now.toLocalDate()) || a.getTime().isAfter(now.toLocalTime()))
                .toList();
    }

    // Etkilenen randevu varsa ve yönetici henüz onaylamadıysa durur; onayladıysa iptal eder
    private static void cancelAfterConfirm(List<Appointment> conflicts, boolean confirmed) {
        if (!conflicts.isEmpty() && !confirmed) {
            throw new ConfirmationRequiredException(conflicts.size());
        }
        conflicts.forEach(a -> a.setStatus(AppointmentStatus.CANCELLED));
    }

    private static Map<DayOfWeek, DoctorSchedule> byDay(List<DoctorSchedule> schedules) {
        return schedules.stream().collect(Collectors.toMap(DoctorSchedule::getDayOfWeek, Function.identity()));
    }
}
