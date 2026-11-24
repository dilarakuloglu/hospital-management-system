package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Tablo 12 - doctor_experiences: hekimin çalıştığı yerler
@Entity
@Table(name = "doctor_experiences")
@Getter
@Setter
@NoArgsConstructor
public class DoctorExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 100)
    private String position; // "Uzman hekim"

    @Column(nullable = false, length = 200)
    private String institution;

    @Column(name = "start_year", nullable = false)
    private Integer startYear;

    @Column(name = "end_year")
    private Integer endYear; // boşsa hâlâ orada çalışıyor
}
