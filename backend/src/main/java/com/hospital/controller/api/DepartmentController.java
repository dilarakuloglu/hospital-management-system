package com.hospital.controller.api;

import com.hospital.dto.DepartmentDto;
import com.hospital.dto.DoctorDto;
import com.hospital.service.DepartmentService;
import com.hospital.service.DoctorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DoctorService doctorService;

    public DepartmentController(DepartmentService departmentService, DoctorService doctorService) {
        this.departmentService = departmentService;
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DepartmentDto> getAll() {
        return departmentService.getAll();
    }

    @GetMapping("/{id}/doctors")
    public List<DoctorDto> getDoctors(@PathVariable Long id) {
        return doctorService.getByDepartment(id);
    }
}
