package com.hospital.security;

import com.hospital.entity.User;
import com.hospital.entity.enums.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// Giriş yapan kullanıcının oturumda saklanan bilgileri
@Getter
public class AppUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String fullName;
    private final String initials; // üst çubuktaki avatar
    private final Role role;
    private final boolean enabled;

    public AppUserDetails(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.initials = user.getInitials();
        this.role = user.getRole();
        this.enabled = user.isEnabled();
    }

    // Spring Security rolleri "ROLE_" ön ekiyle bekler: hasRole('PATIENT') → ROLE_PATIENT
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // Girişte kullanıcı adı olarak e-posta kullanılıyor
    @Override
    public String getUsername() {
        return email;
    }
}
