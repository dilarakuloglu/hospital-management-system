package com.hospital.entity;

import com.hospital.entity.enums.Gender;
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

    // Sadece bu cinsiyetteki hastalar randevu alabilir (Kadın Hastalıkları ve Doğum: FEMALE). null: herkes
    @Enumerated(EnumType.STRING)
    @Column(name = "only_gender", length = 10)
    private Gender onlyGender;

    public boolean accepts(Gender gender) {
        return onlyGender == null || onlyGender == gender;
    }

    /** İlişkinin sahibi Doctor.department alanıdır; burada sadece ters yön (mappedBy). */
    @OneToMany(mappedBy = "department")
    private List<Doctor> doctors = new ArrayList<>();
}
