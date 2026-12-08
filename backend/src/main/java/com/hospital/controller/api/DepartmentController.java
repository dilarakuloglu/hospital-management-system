package com.hospital.controller.api;

import com.hospital.dto.DepartmentDto;
import com.hospital.dto.DepartmentSuggestionDto;
import com.hospital.dto.DoctorDto;
import com.hospital.dto.SuggestDepartmentRequest;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.Gender;
import com.hospital.repository.PatientRepository;
import com.hospital.security.CurrentUser;
import com.hospital.service.DepartmentService;
import com.hospital.service.DepartmentSuggestionService;
import com.hospital.service.DoctorService;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DoctorService doctorService;
    private final DepartmentSuggestionService suggestionService;
    private final PatientRepository patientRepository;

    public DepartmentController(DepartmentService departmentService, DoctorService doctorService,
                                DepartmentSuggestionService suggestionService, PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
        this.departmentService = departmentService;
        this.doctorService = doctorService;
        this.suggestionService = suggestionService;
    }

    @GetMapping
    public List<DepartmentDto> getAll() {
        return departmentService.getAll();
    }

    @GetMapping("/{id}/doctors")
    public List<DoctorDto> getDoctors(@PathVariable Long id) {
        return doctorService.getByDepartment(id);
    }

    // Şikâyet metni adrese (URL) yazılmasın diye GET değil POST; metin istek gövdesinde gider
    @PostMapping("/suggest")
    public DepartmentSuggestionDto suggest(@Valid @RequestBody SuggestDepartmentRequest request) {
        // Hasta değilse (hekim, yönetici) cinsiyet yok, bölümler süzülmez
        Gender gender = patientRepository.findByUserId(CurrentUser.id()).map(Patient::getGender).orElse(null);
        return suggestionService.suggest(request.text(), gender);
    }
}
