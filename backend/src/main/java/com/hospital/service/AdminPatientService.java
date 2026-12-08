package com.hospital.service;

import com.hospital.dto.admin.AdminPatientDetail;
import com.hospital.dto.admin.AdminPatientForm;
import com.hospital.dto.admin.AdminPatientRow;
import com.hospital.entity.Appointment;
import com.hospital.entity.Patient;
import com.hospital.entity.User;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.FieldException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Yönetici Hastalar sayfası: liste, arama, kimlik bilgilerini düzeltme.
// Hasta kimlik bilgilerini kendisi değiştiremez; kayıtta hata varsa danışma buradan düzeltir
@Service
public class AdminPatientService {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final Map<AppointmentStatus, String> STATUS_LABELS = Map.of(
            AppointmentStatus.ACTIVE, "Aktif",
            AppointmentStatus.COMPLETED, "Tamamlandı",
            AppointmentStatus.CANCELLED, "İptal edildi",
            AppointmentStatus.NO_SHOW, "Gelmedi");

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public AdminPatientService(PatientRepository patientRepository, AppointmentRepository appointmentRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // query boşsa hepsi; doluysa ad soyad, T.C. no veya e-postada geçenler (büyük/küçük harf fark etmez)
    @Transactional(readOnly = true)
    public List<AdminPatientRow> list(String query) {
        Map<Long, Long> upcoming = new HashMap<>();
        for (Object[] row : appointmentRepository.countByPatientFrom(AppointmentStatus.ACTIVE, LocalDate.now())) {
            upcoming.put((Long) row[0], (Long) row[1]);
        }
        String q = query == null ? "" : query.trim().toLowerCase(TR);
        return patientRepository.findAllWithUser().stream()
                .filter(p -> q.isEmpty() || matches(p, q))
                .map(p -> new AdminPatientRow(p.getId(), p.getUser().getFullName(), p.getTcNo(),
                        p.getUser().getEmail(), p.getPhone(), p.getBirthDate(), upcoming.getOrDefault(p.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminPatientDetail detail(Long id) {
        Patient patient = find(id);
        User user = patient.getUser();
        List<AdminPatientDetail.Visit> visits = appointmentRepository.findByPatientIdOrderByDateDescTimeDesc(id)
                .stream()
                .map(AdminPatientService::toVisit)
                .toList();
        return new AdminPatientDetail(patient.getId(), user.getFullName(), user.getEmail(), patient.getPhone(),
                patient.getBloodType(), user.getCreatedAt(), visits);
    }

    // Düzenleme formu, hastanın şu anki bilgileriyle dolu
    @Transactional(readOnly = true)
    public AdminPatientForm editForm(Long id) {
        Patient patient = find(id);
        AdminPatientForm form = new AdminPatientForm();
        form.setFirstName(patient.getUser().getFirstName());
        form.setLastName(patient.getUser().getLastName());
        form.setTcNo(patient.getTcNo());
        form.setBirthDate(patient.getBirthDate());
        form.setGender(patient.getGender());
        return form;
    }

    @Transactional
    public void update(Long id, AdminPatientForm form) {
        Patient patient = find(id);
        if (patientRepository.existsByTcNoAndIdNot(form.getTcNo(), id)) {
            throw new FieldException("tcNo", "Bu T.C. kimlik numarası başka bir hastaya kayıtlı");
        }
        patient.getUser().setFirstName(form.getFirstName());
        patient.getUser().setLastName(form.getLastName());
        patient.setTcNo(form.getTcNo());
        patient.setBirthDate(form.getBirthDate());
        patient.setGender(form.getGender());
        // @Transactional: metot bitince değişiklikler kendiliğinden kaydedilir (save çağırmaya gerek yok)
    }

    private Patient find(Long id) {
        return patientRepository.findById(id).orElseThrow(() -> NotFoundException.of("Hasta", id));
    }

    private static boolean matches(Patient p, String q) {
        return p.getUser().getFullName().toLowerCase(TR).contains(q)
                || p.getTcNo().contains(q)
                || p.getUser().getEmail().toLowerCase(TR).contains(q);
    }

    private static AdminPatientDetail.Visit toVisit(Appointment a) {
        return new AdminPatientDetail.Visit(a.getDate(), a.getTime(), a.getDoctor().getDisplayName(),
                a.getDoctor().getDepartment().getName(), STATUS_LABELS.get(a.getStatus()));
    }
}
