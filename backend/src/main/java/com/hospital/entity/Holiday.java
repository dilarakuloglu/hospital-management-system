package com.hospital.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Tablo 7 - holidays
 * Nager.Date API'sinden çekilen resmî tatiller. API'ye her seferinde gitmemek için
 * veritabanında önbellek olarak tutulur; bu günlerde randevu takvimi kapalıdır.
 */
@Entity
@Table(name = "holidays")
@Getter
@Setter
@NoArgsConstructor
public class Holiday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "holiday_date", nullable = false, unique = true)
    private LocalDate date;

    /** Türkçe adı, ör. "Cumhuriyet Bayramı" */
    @Column(name = "local_name", nullable = false, length = 150)
    private String localName;

    /** İngilizce adı, ör. "Republic Day" */
    @Column(length = 150)
    private String name;

    @Column(name = "holiday_year", nullable = false)
    private int year;
}
