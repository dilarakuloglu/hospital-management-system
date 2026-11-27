package com.hospital.service;

import com.hospital.dto.DoctorDto;
import com.hospital.dto.DoctorProfileDto;
import com.hospital.entity.Doctor;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DoctorRatingSummary;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    // Giriş sistemi gelene kadar hekim ekranları bu hekim adına çalışır
    private static final String TEMP_DOCTOR_EMAIL = "mehmet.kaya@hastane.test";

    private final DoctorRepository doctorRepository;
    private final ReviewRepository reviewRepository;

    public DoctorService(DoctorRepository doctorRepository, ReviewRepository reviewRepository) {
        this.doctorRepository = doctorRepository;
        this.reviewRepository = reviewRepository;
    }

    public Doctor currentDoctor() {
        return doctorRepository.findByUserEmail(TEMP_DOCTOR_EMAIL)
                .orElseThrow(() -> new NotFoundException("Hekim bulunamadı"));
    }

    // Bölümdeki aktif hekimler, puan bilgileriyle birlikte
    @Transactional(readOnly = true)
    public List<DoctorDto> getByDepartment(Long departmentId) {
        Map<Long, DoctorRatingSummary> ratings = reviewRepository.ratingSummariesForDepartment(departmentId)
                .stream()
                .collect(Collectors.toMap(DoctorRatingSummary::getDoctorId, Function.identity()));

        return doctorRepository.findByDepartmentIdAndUserEnabledTrue(departmentId)
                .stream()
                .map(doctor -> {
                    DoctorRatingSummary rating = ratings.get(doctor.getId());
                    return rating == null
                            ? DoctorDto.from(doctor, null, 0)
                            : DoctorDto.from(doctor, rating.getAverageRating(), rating.getReviewCount());
                })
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
