package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Tablo 13 - doctor_publications: hekimin bilimsel makaleleri
@Entity
@Table(name = "doctor_publications")
@Getter
@Setter
@NoArgsConstructor
public class DoctorPublication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, length = 200)
    private String authors; // "Kaya M., Yılmaz A."

    @Column(nullable = false, length = 150)
    private String journal;

    // "year" MySQL'de anahtar kelime olduğu için sütun adı farklı
    @Column(name = "publication_year", nullable = false)
    private Integer year;
}
