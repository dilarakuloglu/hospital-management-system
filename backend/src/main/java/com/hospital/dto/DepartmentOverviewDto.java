package com.hospital.dto;

import com.hospital.entity.Department;
import com.hospital.entity.Doctor;

import java.util.List;

// Ana sayfadaki bölüm kartı ve o bölümün hekimleri
public record DepartmentOverviewDto(String name, String description, List<DoctorCard> doctors) {

    public record DoctorCard(String displayName, String initials) {

        public static DoctorCard from(Doctor doctor) {
            return new DoctorCard(doctor.getDisplayName(), initials(doctor.getUser().getFullName()));
        }

        // "Ali Çelik" → "AÇ"
        private static String initials(String fullName) {
            String[] words = fullName.trim().split("\\s+");
            String first = words[0].substring(0, 1);
            String last = words.length > 1 ? words[words.length - 1].substring(0, 1) : "";
            return first + last;
        }
    }

    public static DepartmentOverviewDto from(Department department, List<Doctor> doctors) {
        return new DepartmentOverviewDto(
                department.getName(),
                department.getDescription(),
                doctors.stream().map(DoctorCard::from).toList());
    }
}
