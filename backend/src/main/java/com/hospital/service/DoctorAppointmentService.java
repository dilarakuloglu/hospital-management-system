package com.hospital.service;

import com.hospital.dto.DoctorAppointmentDto;
import com.hospital.dto.DoctorReviewsDto;
import com.hospital.dto.ExaminationDto;
import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Review;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.BusinessException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

// Hekim ekranlarının iş kuralları: günlük liste, muayene kaydı, "gelmedi" ve değerlendirmeler
@Service
public class DoctorAppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ReviewRepository reviewRepository;
    private final DoctorService doctorService;

    public DoctorAppointmentService(AppointmentRepository appointmentRepository,
                                    ReviewRepository reviewRepository,
                                    DoctorService doctorService) {
        this.appointmentRepository = appointmentRepository;
        this.reviewRepository = reviewRepository;
        this.doctorService = doctorService;
    }

    // İptal edilen randevular hekimi ilgilendirmez, listeye gelmez
    @Transactional(readOnly = true)
    public List<DoctorAppointmentDto> getDay(LocalDate date) {
        Long doctorId = doctorService.currentDoctor().getId();
        LocalDate today = LocalDate.now();
        return appointmentRepository
                .findByDoctorIdAndDateAndStatusNotOrderByTimeAsc(doctorId, date, AppointmentStatus.CANCELLED)
                .stream()
                .map(appointment -> DoctorAppointmentDto.from(appointment, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public ExaminationDto getExamination(Long appointmentId) {
        return ExaminationDto.from(findOwnAppointment(appointmentId), LocalDate.now());
    }

    // Kayıt yoksa oluşturulur, varsa güncellenir (hekim sonradan düzeltebilir)
    @Transactional
    public ExaminationDto saveRecord(Long appointmentId, MedicalRecordRequest request) {
        Appointment appointment = findOwnAppointment(appointmentId);
        LocalDate today = LocalDate.now();

        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.NO_SHOW) {
            throw new BusinessException("İptal edilen ya da gelinmeyen randevuya muayene kaydı girilemez");
        }
        // Hasta erken gelebilir diye saate değil güne bakılır
        if (appointment.getDate().isAfter(today)) {
            throw new BusinessException("Günü gelmemiş randevuya muayene kaydı girilemez");
        }

        MedicalRecord record = appointment.getMedicalRecord();
        if (record == null) {
            record = new MedicalRecord();
            record.setAppointment(appointment);
            appointment.setMedicalRecord(record); // cascade: transaction sonunda kaydedilir
        }
        record.setDiagnosis(request.diagnosis().trim());
        record.setFindings(blankToNull(request.findings()));
        record.setTreatment(blankToNull(request.treatment()));
        appointment.setStatus(AppointmentStatus.COMPLETED);

        return ExaminationDto.from(appointment, today);
    }

    @Transactional
    public void markNoShow(Long appointmentId) {
        Appointment appointment = findOwnAppointment(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.ACTIVE) {
            throw new BusinessException("Sadece bekleyen randevular \"gelmedi\" olarak işaretlenebilir");
        }
        // Saati gelmeden "gelmedi" denemez
        LocalDateTime start = LocalDateTime.of(appointment.getDate(), appointment.getTime());
        if (start.isAfter(LocalDateTime.now())) {
            throw new BusinessException("Randevu saati gelmeden \"gelmedi\" olarak işaretlenemez");
        }
        appointment.setStatus(AppointmentStatus.NO_SHOW);
    }

    // Tek sorguyla bütün değerlendirmeler gelir; ortalama ve dağılım bu listeden hesaplanır
    @Transactional(readOnly = true)
    public DoctorReviewsDto getReviews() {
        Long doctorId = doctorService.currentDoctor().getId();
        List<Review> reviews = reviewRepository
                .findByAppointmentDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(doctorId);

        // Hiç değerlendirme yoksa ortalama null: ekranda "henüz yok" yazılır, 0 puan gibi görünmez
        Double average = reviews.isEmpty()
                ? null
                : reviews.stream().mapToInt(Review::getRating).average().orElseThrow();

        // 5, 4, 3, 2, 1 sırasıyla; hiç verilmeyen puan da 0 ile listede olur
        List<DoctorReviewsDto.RatingCount> distribution = IntStream
                .iterate(5, rating -> rating >= 1, rating -> rating - 1)
                .mapToObj(rating -> new DoctorReviewsDto.RatingCount(rating,
                        reviews.stream().filter(r -> r.getRating() == rating).count()))
                .toList();

        return new DoctorReviewsDto(average, reviews.size(), distribution,
                reviews.stream().map(DoctorReviewsDto.Item::from).toList());
    }

    // Başka hekimin randevusu "yok" sayılır, varlığı bile belli edilmez
    private Appointment findOwnAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.of("Randevu", appointmentId));
        if (!appointment.getDoctor().getId().equals(doctorService.currentDoctor().getId())) {
            throw NotFoundException.of("Randevu", appointmentId);
        }
        return appointment;
    }

    private String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
