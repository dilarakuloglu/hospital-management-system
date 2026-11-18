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

    public String getDisplayName() {
        return title + " " + user.getFullName();
    }
}
