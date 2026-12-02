package com.hospital.repository;

import com.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // @EntityGraph: user ve department'ı aynı sorguda JOIN ile çeker (N+1 sorgu problemini önler)
    @EntityGraph(attributePaths = {"user", "department"})
    List<Doctor> findByDepartmentIdAndUserEnabledTrue(Long departmentId);

    @EntityGraph(attributePaths = {"user", "department"})
    List<Doctor> findAllByOrderByIdAsc();

    // Ana sayfa: hesabı aktif tüm hekimler
    @EntityGraph(attributePaths = {"user", "department"})
    List<Doctor> findByUserEnabledTrue();

    Optional<Doctor> findByUserEmail(String email);

    Optional<Doctor> findByUserId(Long userId);

    long countByDepartmentId(Long departmentId);
}
