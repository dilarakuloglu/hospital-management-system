package com.hospital.service;

import com.hospital.dto.admin.AdminDoctorRow;
import com.hospital.dto.admin.AdminLeaveForm;
import com.hospital.dto.admin.AdminLeavesDto;
import com.hospital.entity.DoctorLeave;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DoctorLeaveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

// Yönetici İzinler sayfası. Ekleme ve silme kuralları AdminDoctorService'te; burası onları çağırır
@Service
public class AdminLeaveService {

    private final DoctorLeaveRepository leaveRepository;
    private final AdminDoctorService doctorService;

    public AdminLeaveService(DoctorLeaveRepository leaveRepository, AdminDoctorService doctorService) {
        this.leaveRepository = leaveRepository;
        this.doctorService = doctorService;
    }

    @Transactional(readOnly = true)
    public AdminLeavesDto list() {
        LocalDate today = LocalDate.now();
        List<AdminLeavesDto.Row> rows = leaveRepository.findAllWithDoctor().stream()
                .map(l -> toRow(l, today))
                .toList();
        List<AdminLeavesDto.Row> current = rows.stream()
                .filter(r -> !r.endDate().isBefore(today))
                .toList();
        // Geçmiş izinler en yeniden eskiye
        List<AdminLeavesDto.Row> past = rows.stream()
                .filter(r -> r.endDate().isBefore(today))
                .sorted(Comparator.comparing(AdminLeavesDto.Row::startDate).reversed())
                .toList();
        return new AdminLeavesDto(current, past);
    }

    // Formdaki hekim listesi: sadece aktif hekimler
    public List<AdminDoctorRow> activeDoctors() {
        return doctorService.list().stream().filter(AdminDoctorRow::enabled).toList();
    }

    // Döner: iptal edilen randevu sayısı
    public int add(AdminLeaveForm form) {
        return doctorService.addLeave(form.getDoctorId(), form);
    }

    @Transactional
    public void delete(Long leaveId) {
        DoctorLeave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> NotFoundException.of("İzin", leaveId));
        doctorService.deleteLeave(leave.getDoctor().getId(), leaveId);
    }

    private static AdminLeavesDto.Row toRow(DoctorLeave l, LocalDate today) {
        return new AdminLeavesDto.Row(l.getId(), l.getDoctor().getId(), l.getDoctor().getDisplayName(),
                l.getDoctor().getDepartment().getName(), l.getStartDate(), l.getEndDate(), l.getReason(),
                ChronoUnit.DAYS.between(l.getStartDate(), l.getEndDate()) + 1, l.covers(today));
    }
}
