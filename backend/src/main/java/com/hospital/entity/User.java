package com.hospital.entity;

import com.hospital.entity.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Tablo 1 - users
 * Giriş bilgilerini tutar. Rol bilgisine göre kişinin profili
 * patients veya doctors tablosunda bulunur (bire-bir ilişki).
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** BCrypt ile hash'lenmiş şifre - düz metin asla saklanmaz. */
    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // "Ali Çelik" → "AÇ" (avatar dairesinde gösterilir); küçük harfle yazılmış adlar da büyük harfe çevrilir
    public String getInitials() {
        String[] words = getFullName().trim().split("\\s+");
        String first = words[0].substring(0, 1);
        String last = words.length > 1 ? words[words.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase(Locale.forLanguageTag("tr"));
    }
}
