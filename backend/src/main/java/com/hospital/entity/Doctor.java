package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablo 4 - doctors
 * Hekim profili. users ile BİRE-BİR, departments ile ÇOKA-BİR ilişkilidir.
 */
@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    /** Ör. "Uzm. Dr.", "Doç. Dr.", "Prof. Dr." */
    @Column(nullable = false, length = 30)
    private String title;

    @Column(name = "room_number", length = 10)
    private String roomNumber;

    /** Hekim silinirse çalışma takvimi de silinir (cascade + orphanRemoval). */
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DoctorSchedule> schedules = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DoctorLeave> leaves = new ArrayList<>();

    // Özgeçmiş

    @Column(length = 2000)
    private String biography;

    @Column(name = "career_start_year")
    private Integer careerStartYear; // "18 yıllık deneyim" bundan hesaplanır

    // @OrderBy: liste veritabanından bu sırayla gelir (en yeni üstte)
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("endYear DESC")
    private List<DoctorEducation> educations = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startYear DESC")
    private List<DoctorExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("year DESC")
    private List<DoctorPublication> publications = new ArrayList<>();

    // Tek bir metinden oluşan listeler için ayrı entity gerekmez: @ElementCollection
    // kendi tablosunu (doctor_id + değer) oluşturur. @OrderColumn yazılış sırasını saklar.
    @ElementCollection
    @CollectionTable(name = "doctor_expertise_areas", joinColumns = @JoinColumn(name = "doctor_id"))
    @OrderColumn(name = "position")
    @Column(name = "area", nullable = false, length = 150)
    private List<String> expertiseAreas = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "doctor_memberships", joinColumns = @JoinColumn(name = "doctor_id"))
    @OrderColumn(name = "position")
    @Column(name = "organization", nullable = false, length = 200)
    private List<String> memberships = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "doctor_languages", joinColumns = @JoinColumn(name = "doctor_id"))
    @OrderColumn(name = "position")
    @Column(name = "language", nullable = false, length = 50)
    private List<String> languages = new ArrayList<>();

    public String getDisplayName() {
        return title + " " + user.getFullName();
    }

    // "Ali Çelik" → "AÇ" (avatar dairesinde gösterilir)
    public String getInitials() {
        String[] words = user.getFullName().trim().split("\\s+");
        String first = words[0].substring(0, 1);
        String last = words.length > 1 ? words[words.length - 1].substring(0, 1) : "";
        return first + last;
    }
}
