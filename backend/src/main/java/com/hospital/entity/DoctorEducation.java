package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Tablo 11 - doctor_educations: hekimin aldığı eğitimler (tıp fakültesi, uzmanlık, doçentlik...)
@Entity
@Table(name = "doctor_educations")
@Getter
@Setter
@NoArgsConstructor
public class DoctorEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 100)
    private String degree; // "Kardiyoloji uzmanlığı"

    @Column(nullable = false, length = 200)
    private String institution; // "Hacettepe Üniversitesi Tıp Fakültesi"

    @Column(name = "start_year")
    private Integer startYear; // doçentlik gibi tek yıllık kayıtlarda boş

    @Column(name = "end_year", nullable = false)
    private Integer endYear;
}
