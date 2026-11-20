package com.hospital.dto;

import com.hospital.entity.Department;

// Randevu al ekranındaki bölümler için 
public record DepartmentDto(Long id, String name, String description) {

    public static DepartmentDto from(Department department) {
        return new DepartmentDto(department.getId(), department.getName(), department.getDescription());
    }
}
