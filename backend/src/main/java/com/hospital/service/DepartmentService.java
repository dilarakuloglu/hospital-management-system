package com.hospital.service;

import com.hospital.dto.DepartmentDto;
import com.hospital.dto.DepartmentOverviewDto;
import com.hospital.entity.Doctor;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    public DepartmentService(DepartmentRepository departmentRepository, DoctorRepository doctorRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
    }

    // Tüm bölümleri ada göre sıralı getirir - randevu alma ekranında
    @Transactional(readOnly = true)
    public List<DepartmentDto> getAll() {
        return departmentRepository.findAllByOrderByNameAsc()
                .stream()
                .map(DepartmentDto::from)
                .toList();
    }

    // Ana sayfa: her bölüm ve o bölümün aktif hekimleri (iki sorgu, hekimler Java'da gruplanır)
    @Transactional(readOnly = true)
    public List<DepartmentOverviewDto> getOverview() {
        Map<Long, List<Doctor>> doctorsByDepartment = doctorRepository.findByUserEnabledTrue()
                .stream()
                .sorted(Comparator.comparing(doctor -> doctor.getUser().getFullName()))
                .collect(Collectors.groupingBy(doctor -> doctor.getDepartment().getId()));

        return departmentRepository.findAllByOrderByNameAsc()
                .stream()
                .map(department -> DepartmentOverviewDto.from(
                        department, doctorsByDepartment.getOrDefault(department.getId(), List.of())))
                .toList();
    }
}
