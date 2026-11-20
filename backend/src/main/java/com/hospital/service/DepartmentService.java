package com.hospital.service;

import com.hospital.dto.DepartmentDto;
import com.hospital.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // Tüm bölümleri ada göre sıralı getirir - randevu alma ekranında
    @Transactional(readOnly = true)
    public List<DepartmentDto> getAll() {
        return departmentRepository.findAllByOrderByNameAsc()
                .stream()
                .map(DepartmentDto::from)
                .toList();
    }
}
