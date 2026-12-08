package com.hospital.dto;

import com.hospital.entity.Department;
import com.hospital.entity.enums.Gender;

// Randevu al ekranındaki bölümler için 
// onlyGender: null değilse bölüm sadece o cinsiyetteki hastalara randevu verir
public record DepartmentDto(Long id, String name, String description, Gender onlyGender) {

    public static DepartmentDto from(Department department) {
        return new DepartmentDto(department.getId(), department.getName(), department.getDescription(),
                department.getOnlyGender());
    }
}
