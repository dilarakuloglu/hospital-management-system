package com.hospital.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

// Uygulama her açıldığında örnek verideki eksikleri ekler; var olan kayıtlara dokunmaz.
// Böylece listeye yeni bölüm/hekim eklenince veritabanını silmeye gerek kalmaz.
// CommandLineRunner: Spring, uygulama ayağa kalktıktan sonra run() metodunu otomatik çağırır.
// Tüm örnek hesapların şifresi: Test1234! (sadece geliştirme/deneme amaçlı)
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
    private final ObjectMapper objectMapper;

    public DataInitializer(UserRepository userRepository, DepartmentRepository departmentRepository,
                           DoctorRepository doctorRepository, PatientRepository patientRepository,
                           PasswordEncoder passwordEncoder, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) {
        long usersBefore = userRepository.count();

        // 1) Yönetici
        if (!userRepository.existsByEmail("admin@hastane.test")) {
            createUser("admin@hastane.test", "Sistem", "Yöneticisi", Role.ADMIN);
        }

        // 2) Bölümler (varsa veritabanındaki kullanılır)
        Department kardiyoloji = department("Kardiyoloji", "Kalp ve damar hastalıkları");
        Department dahiliye = department("Dahiliye", "İç hastalıkları");
        Department goz = department("Göz Hastalıkları", "Görme ve göz sağlığı");
        Department kbb = department("Kulak Burun Boğaz", "KBB hastalıkları");
        Department ortopedi = department("Ortopedi", "Kemik, eklem ve kas sistemi");
        Department noroloji = department("Nöroloji", "Beyin ve sinir sistemi hastalıkları");
        Department dermatoloji = department("Dermatoloji", "Cilt, saç ve tırnak hastalıkları");
        Department kadinDogum = department("Kadın Hastalıkları ve Doğum", "Kadın sağlığı ve gebelik takibi");

        // 3) Hekimler + haftalık çalışma takvimleri (e-postası zaten kayıtlıysa atlanır)
        createDoctorIfMissing("ayse.yilmaz@hastane.test", "Ayşe", "Yılmaz", "Uzm. Dr.", "204", kardiyoloji)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "12:00", 20));
        createDoctorIfMissing("mehmet.kaya@hastane.test", "Mehmet", "Kaya", "Doç. Dr.", "210", kardiyoloji)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY), "13:00", "17:00", 30));

        createDoctorIfMissing("zeynep.demir@hastane.test", "Zeynep", "Demir", "Uzm. Dr.", "101", dahiliye)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "16:00", 15));
        createDoctorIfMissing("ali.celik@hastane.test", "Ali", "Çelik", "Prof. Dr.", "105", dahiliye)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                        "10:00", "14:00", 20));

        createDoctorIfMissing("elif.sahin@hastane.test", "Elif", "Şahin", "Uzm. Dr.", "305", goz)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "08:30", "12:30", 15));
        createDoctorIfMissing("can.ozturk@hastane.test", "Can", "Öztürk", "Op. Dr.", "308", goz)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                        "13:00", "17:00", 20));

        createDoctorIfMissing("burak.aydin@hastane.test", "Burak", "Aydın", "Op. Dr.", "312", kbb)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "13:00", "17:00", 20));
        createDoctorIfMissing("selin.kurt@hastane.test", "Selin", "Kurt", "Uzm. Dr.", "315", kbb)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "12:00", 20));

        createDoctorIfMissing("murat.yildiz@hastane.test", "Murat", "Yıldız", "Op. Dr.", "402", ortopedi)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "12:00", 20));
        createDoctorIfMissing("gizem.aksoy@hastane.test", "Gizem", "Aksoy", "Doç. Dr.", "405", ortopedi)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY), "13:00", "17:00", 30));

        createDoctorIfMissing("okan.polat@hastane.test", "Okan", "Polat", "Uzm. Dr.", "410", noroloji)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "13:00", "16:00", 20));
        createDoctorIfMissing("nur.erdem@hastane.test", "Nur", "Erdem", "Prof. Dr.", "412", noroloji)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), "09:00", "12:00", 30));

        createDoctorIfMissing("derya.gunes@hastane.test", "Derya", "Güneş", "Uzm. Dr.", "501", dermatoloji)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "12:00", 15));
        createDoctorIfMissing("kerem.tas@hastane.test", "Kerem", "Taş", "Uzm. Dr.", "503", dermatoloji)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY),
                        "13:00", "17:00", 15));

        createDoctorIfMissing("esra.cinar@hastane.test", "Esra", "Çınar", "Op. Dr.", "510", kadinDogum)
                .ifPresent(d -> addSchedule(d, WEEKDAYS, "09:00", "13:00", 20));
        createDoctorIfMissing("hakan.sen@hastane.test", "Hakan", "Şen", "Doç. Dr.", "512", kadinDogum)
                .ifPresent(d -> addSchedule(d, List.of(DayOfWeek.MONDAY, DayOfWeek.THURSDAY), "13:00", "17:00", 20));

        // 4) Hastalar
        createPatientIfMissing("hasta1@hastane.test", "Deniz", "Arslan", "10000000146",
                LocalDate.of(1995, 4, 12), Gender.FEMALE, "A Rh+", "05551112233");
        createPatientIfMissing("hasta2@hastane.test", "Emre", "Koç", "10000000210",
                LocalDate.of(1988, 9, 3), Gender.MALE, "0 Rh-", "05554445566");

        long added = userRepository.count() - usersBefore;
        if (added > 0) {
            log.info("Örnek veri: {} yeni kullanıcı eklendi ({} bölüm, {} hekim)",
                    added, departmentRepository.count(), doctorRepository.count());
        }

        // 5) Hekim özgeçmişleri (JSON dosyasından)
        loadDoctorProfiles();
    }

    // Özgeçmişi henüz boş olan hekimlere JSON'daki bilgileri yükler
    private void loadDoctorProfiles() {
        List<DoctorProfileSeed> profiles = readProfilesJson();
        int loaded = 0;
        for (DoctorProfileSeed profile : profiles) {
            Doctor doctor = doctorRepository.findByUserEmail(profile.email()).orElse(null);
            if (doctor == null || doctor.getBiography() != null) {
                continue; // hekim yok ya da özgeçmişi zaten yüklü
            }
            applyProfile(doctor, profile);
            loaded++;
        }
        if (loaded > 0) {
            log.info("Örnek veri: {} hekimin özgeçmişi yüklendi", loaded);
        }
    }

    private List<DoctorProfileSeed> readProfilesJson() {
        // src/main/resources altındaki dosyalar "classpath"tedir
        try (InputStream in = new ClassPathResource("seed/doctor-profiles.json").getInputStream()) {
            // TypeReference: "List<DoctorProfileSeed>" tipini Jackson'a çalışma anında söylemenin yolu
            return objectMapper.readValue(in, new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new UncheckedIOException("seed/doctor-profiles.json okunamadı", e);
        }
    }

    // Hekim bu transaction içinde yönetilen (managed) bir nesne: save() çağırmaya gerek yok,
    // değişiklikler ve cascade sayesinde yeni eğitim/deneyim/yayın satırları commit'te yazılır
    private void applyProfile(Doctor doctor, DoctorProfileSeed profile) {
        doctor.setBiography(profile.biography());
        doctor.setCareerStartYear(profile.careerStartYear());
        doctor.getExpertiseAreas().addAll(profile.expertiseAreas());
        doctor.getMemberships().addAll(profile.memberships());
        doctor.getLanguages().addAll(profile.languages());

        for (DoctorProfileSeed.Education e : profile.educations()) {
            DoctorEducation education = new DoctorEducation();
            education.setDoctor(doctor);
            education.setDegree(e.degree());
            education.setInstitution(e.institution());
            education.setStartYear(e.startYear());
            education.setEndYear(e.endYear());
            doctor.getEducations().add(education);
        }
        for (DoctorProfileSeed.Experience e : profile.experiences()) {
            DoctorExperience experience = new DoctorExperience();
            experience.setDoctor(doctor);
            experience.setPosition(e.position());
            experience.setInstitution(e.institution());
            experience.setStartYear(e.startYear());
            experience.setEndYear(e.endYear());
            doctor.getExperiences().add(experience);
        }
        for (DoctorProfileSeed.Publication p : profile.publications()) {
            DoctorPublication publication = new DoctorPublication();
            publication.setDoctor(doctor);
            publication.setTitle(p.title());
            publication.setAuthors(p.authors());
            publication.setJournal(p.journal());
            publication.setYear(p.year());
            doctor.getPublications().add(publication);
        }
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

    // Bölüm varsa onu döner, yoksa oluşturur
    private Department department(String name, String description) {
        return departmentRepository.findByName(name)
                .orElseGet(() -> createDepartment(name, description));
    }

    private Department createDepartment(String name, String description) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(description);
        return departmentRepository.save(d);
    }

    // Yeni hekim oluşturulduysa döner; e-posta zaten kayıtlıysa boş döner (takvimi tekrar eklenmesin diye)
    private Optional<Doctor> createDoctorIfMissing(String email, String firstName, String lastName,
                                                   String title, String room, Department department) {
        if (userRepository.existsByEmail(email)) {
            return Optional.empty();
        }
        Doctor doctor = new Doctor();
        doctor.setUser(createUser(email, firstName, lastName, Role.DOCTOR));
        doctor.setTitle(title);
        doctor.setRoomNumber(room);
        doctor.setDepartment(department);
        return Optional.of(doctorRepository.save(doctor));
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

    private void createPatientIfMissing(String email, String firstName, String lastName, String tcNo,
                                        LocalDate birthDate, Gender gender, String bloodType, String phone) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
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
