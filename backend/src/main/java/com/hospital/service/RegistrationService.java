package com.hospital.service;

import com.hospital.dto.RegisterForm;
import com.hospital.entity.Patient;
import com.hospital.entity.User;
import com.hospital.entity.enums.Role;
import com.hospital.exception.FieldException;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Kayıt formu tek seferde iki tabloya yazar: users (giriş bilgisi) + patients (hasta profili)
@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PatientRepository patientRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // @Transactional: patients satırı yazılamazsa users satırı da geri alınır (ya ikisi ya hiçbiri)
    @Transactional
    public void registerPatient(RegisterForm form) {
        if (!form.getPassword().equals(form.getPasswordRepeat())) {
            throw new FieldException("passwordRepeat", "Şifreler aynı değil");
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new FieldException("email", "Bu e-posta adresiyle kayıtlı bir hesap var");
        }
        if (patientRepository.existsByTcNo(form.getTcNo())) {
            throw new FieldException("tcNo", "Bu T.C. kimlik numarasıyla kayıtlı bir hesap var");
        }

        User user = new User();
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword())); // düz şifre asla saklanmaz
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setRole(Role.PATIENT);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setTcNo(form.getTcNo());
        patient.setBirthDate(form.getBirthDate());
        patient.setGender(form.getGender());
        patient.setPhone(form.getPhone());
        patientRepository.save(patient);
    }
}
