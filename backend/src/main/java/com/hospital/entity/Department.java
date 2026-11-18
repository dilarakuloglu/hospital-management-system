package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablo 3 - departments
 * Poliklinik bölümleri. Bir bölümde birden çok hekim çalışır (BİRE-ÇOK).
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    /** İlişkinin sahibi Doctor.department alanıdır; burada sadece ters yön (mappedBy). */
    @OneToMany(mappedBy = "department")
    private List<Doctor> doctors = new ArrayList<>();
}
