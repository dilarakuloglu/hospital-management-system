package com.hospital.repository;

import com.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserId(Long userId);

    Optional<Patient> findByUserEmail(String email);

    boolean existsByTcNo(String tcNo);

    // Aynı T.C. no başka bir hastada var mı (düzenlenen hasta hariç)
    boolean existsByTcNoAndIdNot(String tcNo, Long id);

    // Yönetici Hastalar listesi: kullanıcı bilgisi de tek sorguda gelsin (her hasta için ayrı sorgu olmasın)
    @Query("select p from Patient p join fetch p.user order by p.user.firstName, p.user.lastName")
    List<Patient> findAllWithUser();
}
