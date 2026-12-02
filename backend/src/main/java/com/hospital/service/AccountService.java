package com.hospital.service;

import com.hospital.dto.MeDto;
import com.hospital.entity.Doctor;
import com.hospital.entity.enums.Role;
import com.hospital.repository.DoctorRepository;
import com.hospital.security.AppUserDetails;
import com.hospital.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final DoctorRepository doctorRepository;

    public AccountService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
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
        return new MeDto(user.getId(), displayName, user.getRole());
    }
}
