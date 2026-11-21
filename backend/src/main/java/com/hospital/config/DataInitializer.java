package com.hospital.config;

import com.hospital.entity.*;
import com.hospital.entity.enums.Gender;
import com.hospital.entity.enums.Role;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Uygulama ilk açıldığında (users tablosu boşsa) örnek veri ekler.
 * CommandLineRunner: Spring, uygulama ayağa kalktıktan sonra run() metodunu otomatik çağırır.
 *
 * Tüm örnek hesapların şifresi: Test1234!  (sadece geliştirme/deneme amaçlı)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String DEMO_PASSWORD = "Test1234!";

    private static final List<DayOfWeek> WEEKDAYS = List.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, DepartmentRepository departmentRepository,
                           DoctorRepository doctorRepository, PatientRepository patientRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // veri zaten var, tekrar ekleme
        }

        // 1) Yönetici
        createUser("admin@hastane.test", "Sistem", "Yöneticisi", Role.ADMIN);

        // 2) Bölümler
        Department kardiyoloji = createDepartment("Kardiyoloji", "Kalp ve damar hastalıkları");
        Department dahiliye = createDepartment("Dahiliye", "İç hastalıkları");
        Department goz = createDepartment("Göz Hastalıkları", "Görme ve göz sağlığı");
        Department kbb = createDepartment("Kulak Burun Boğaz", "KBB hastalıkları");

        // 3) Hekimler + haftalık çalışma takvimleri
        Doctor ayse = createDoctor("ayse.yilmaz@hastane.test", "Ayşe", "Yılmaz", "Uzm. Dr.", "204", kardiyoloji);
        addSchedule(ayse, WEEKDAYS, "09:00", "12:00", 20);

        Doctor mehmet = createDoctor("mehmet.kaya@hastane.test", "Mehmet", "Kaya", "Doç. Dr.", "210", kardiyoloji);
        addSchedule(mehmet, List.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY), "13:00", "17:00", 30);

        Doctor zeynep = createDoctor("zeynep.demir@hastane.test", "Zeynep", "Demir", "Uzm. Dr.", "101", dahiliye);
        addSchedule(zeynep, WEEKDAYS, "09:00", "16:00", 15);

        Doctor ali = createDoctor("ali.celik@hastane.test", "Ali", "Çelik", "Prof. Dr.", "105", dahiliye);
        addSchedule(ali, List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), "10:00", "14:00", 20);

        Doctor elif = createDoctor("elif.sahin@hastane.test", "Elif", "Şahin", "Uzm. Dr.", "305", goz);
        addSchedule(elif, WEEKDAYS, "08:30", "12:30", 15);

        Doctor burak = createDoctor("burak.aydin@hastane.test", "Burak", "Aydın", "Op. Dr.", "312", kbb);
        addSchedule(burak, WEEKDAYS, "13:00", "17:00", 20);

        // 4) Hastalar
        createPatient("hasta1@hastane.test", "Deniz", "Arslan", "10000000146",
                LocalDate.of(1995, 4, 12), Gender.FEMALE, "A Rh+", "05551112233");
        createPatient("hasta2@hastane.test", "Emre", "Koç", "10000000210",
                LocalDate.of(1988, 9, 3), Gender.MALE, "0 Rh-", "05554445566");

        log.info("Örnek veri eklendi: 1 yönetici, 4 bölüm, 6 hekim, 2 hasta");
    }

    // Yardımcı metotlar

    private User createUser(String email, String firstName, String lastName, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD)); // şifre BCrypt hash'i olarak saklanır
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        return userRepository.save(user);
    }

    private Department createDepartment(String name, String description) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(description);
        return departmentRepository.save(d);
    }

    private Doctor createDoctor(String email, String firstName, String lastName,
                                String title, String room, Department department) {
        Doctor doctor = new Doctor();
        doctor.setUser(createUser(email, firstName, lastName, Role.DOCTOR));
        doctor.setTitle(title);
        doctor.setRoomNumber(room);
        doctor.setDepartment(department);
        return doctorRepository.save(doctor);
    }

    // Takvimler doctor.schedules listesine eklenir; cascade = ALL sayesinde kendiliğinden kaydedilir.
    private void addSchedule(Doctor doctor, List<DayOfWeek> days, String start, String end, int slotMinutes) {
        for (DayOfWeek day : days) {
            DoctorSchedule s = new DoctorSchedule();
            s.setDoctor(doctor);
            s.setDayOfWeek(day);
            s.setStartTime(LocalTime.parse(start));
            s.setEndTime(LocalTime.parse(end));
            s.setSlotMinutes(slotMinutes);
            doctor.getSchedules().add(s);
        }
    }

    private void createPatient(String email, String firstName, String lastName, String tcNo,
                               LocalDate birthDate, Gender gender, String bloodType, String phone) {
        Patient p = new Patient();
        p.setUser(createUser(email, firstName, lastName, Role.PATIENT));
        p.setTcNo(tcNo);
        p.setBirthDate(birthDate);
        p.setGender(gender);
        p.setBloodType(bloodType);
        p.setPhone(phone);
        patientRepository.save(p);
    }
}
