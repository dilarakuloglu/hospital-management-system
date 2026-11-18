package com.hospital.entity;

import com.hospital.entity.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Tablo 8 - appointments
 * Randevu. patients ve doctors ile ÇOKA-BİR ilişkilidir.
 * Aynı hekim + tarih + saat için tek aktif randevu kuralı servis katmanında kontrol edilir
 * (iptal edilen randevunun saati tekrar alınabilsin diye unique constraint kullanılmadı).
 */
@Entity
@Table(name = "appointments",
        indexes = @Index(name = "idx_appointment_doctor_date", columnList = "doctor_id, appointment_date"))
@Getter
@Setter
@NoArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate date;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.ACTIVE;

    /** Hastanın randevu alırken yazdığı şikâyet. */
    @Column(length = 500)
    private String complaint;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private MedicalRecord medicalRecord;

    @OneToOne(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Review review;
}
