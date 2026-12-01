package com.hospital.service;

import com.hospital.dto.DoctorDto;
import com.hospital.dto.DoctorProfileDto;
import com.hospital.entity.Doctor;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class DoctorService {

    // Giriş sistemi gelene kadar hekim ekranları bu hekim adına çalışır
    private static final String TEMP_DOCTOR_EMAIL = "mehmet.kaya@hastane.test";

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public Doctor currentDoctor() {
        return doctorRepository.findByUserEmail(TEMP_DOCTOR_EMAIL)
                .orElseThrow(() -> new NotFoundException("Hekim bulunamadı"));
    }

    // Bölümdeki aktif hekimler, ada göre sıralı
    @Transactional(readOnly = true)
    public List<DoctorDto> getByDepartment(Long departmentId) {
        return doctorRepository.findByDepartmentIdAndUserEnabledTrue(departmentId)
                .stream()
                .map(DoctorDto::from)
                .sorted(Comparator.comparing(DoctorDto::displayName))
                .toList();
    }

    // Özgeçmiş sayfası. Listeler LAZY; transaction açıkken DTO'ya kopyalanır,
    // her biri ilk okunduğunda kendi küçük sorgusuyla gelir.
    @Transactional(readOnly = true)
    public DoctorProfileDto getProfile(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .filter(d -> d.getUser().isEnabled()) // pasif hekimin sayfası da yokmuş gibi davranır
                .orElseThrow(() -> NotFoundException.of("Hekim", id));
        return DoctorProfileDto.from(doctor);
    }
}
