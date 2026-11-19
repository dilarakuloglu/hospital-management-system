package com.hospital.repository;

import com.hospital.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data, metot adından SQL üretir: SELECT ... WHERE email = ?
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
