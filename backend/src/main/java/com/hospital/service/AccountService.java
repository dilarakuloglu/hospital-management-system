package com.hospital.service;

import com.hospital.dto.ChangePasswordRequest;
import com.hospital.dto.MeDto;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.User;
import com.hospital.entity.enums.Gender;
import com.hospital.entity.enums.Role;
import com.hospital.exception.BusinessException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import com.hospital.security.AppUserDetails;
import com.hospital.security.CurrentUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(DoctorRepository doctorRepository, PatientRepository patientRepository,
                          UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public MeDto me() {
        AppUserDetails user = CurrentUser.get();
        String displayName = user.getFullName();
        // Hekimler unvanıyla görünür: "Doç. Dr. Mehmet Kaya"
        if (user.getRole() == Role.DOCTOR) {
            displayName = doctorRepository.findByUserId(user.getId())
                    .map(Doctor::getDisplayName)
                    .orElse(displayName);
        }
        Gender gender = user.getRole() == Role.PATIENT
                ? patientRepository.findByUserId(user.getId()).map(Patient::getGender).orElse(null)
                : null;
        return new MeDto(user.getId(), displayName, user.getRole(), gender);
    }

    // Şifre değiştirme: önce mevcut şifre doğrulanır (oturumu açık bırakılmış bir bilgisayarda başkası değiştiremesin)
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = userRepository.findById(CurrentUser.id())
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));

        // matches: düz şifreyi veritabanındaki BCrypt hash'iyle karşılaştırır
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BusinessException("Mevcut şifre yanlış");
        }
        if (!request.newPassword().equals(request.newPasswordRepeat())) {
            throw new BusinessException("Yeni şifreler aynı değil");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new BusinessException("Yeni şifre eskisiyle aynı olamaz");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword())); // dirty checking ile kaydedilir
    }
}
