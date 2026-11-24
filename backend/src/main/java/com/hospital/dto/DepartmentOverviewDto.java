package com.hospital.dto;

import com.hospital.entity.Department;
import com.hospital.entity.Doctor;

import java.util.List;

// Ana sayfadaki bölüm kartı ve o bölümün hekimleri
public record DepartmentOverviewDto(String name, String description, List<DoctorCard> doctors) {

    public record DoctorCard(Long id, String displayName, String initials) {

        public static DoctorCard from(Doctor doctor) {
            return new DoctorCard(doctor.getId(), doctor.getDisplayName(), doctor.getInitials());
        }
    }

    public static DepartmentOverviewDto from(Department department, List<Doctor> doctors) {
        return new DepartmentOverviewDto(
                department.getName(),
                department.getDescription(),
                doctors.stream().map(DoctorCard::from).toList());
    }
}
