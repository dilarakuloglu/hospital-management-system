package com.hospital.dto;

import com.hospital.entity.Doctor;
import com.hospital.entity.DoctorEducation;
import com.hospital.entity.DoctorExperience;
import com.hospital.entity.DoctorPublication;
import com.hospital.entity.DoctorSchedule;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// Hekim özgeçmiş sayfası (/hekimler/{id}) için gereken her şey
public record DoctorProfileDto(
        Long id,
        String displayName,
        String initials,
        Long departmentId,
        String departmentName,
        String roomNumber,
        Integer yearsOfExperience,
        String biography,
        List<String> expertiseAreas,
        List<Period> educations,
        List<Period> experiences,
        List<Publication> publications,
        List<String> memberships,
        List<String> languages,
        List<WorkingDay> workingDays) {

    private static final Locale TURKISH = Locale.forLanguageTag("tr");

    // Eğitim ve deneyim aynı biçimde gösterilir: yıl aralığı, başlık, kurum
    public record Period(String years, String title, String institution) {

        static Period from(DoctorEducation e) {
            return new Period(years(e.getStartYear(), e.getEndYear()), e.getDegree(), e.getInstitution());
        }

        static Period from(DoctorExperience e) {
            String end = e.getEndYear() == null ? "halen" : e.getEndYear().toString();
            return new Period(e.getStartYear() + " – " + end, e.getPosition(), e.getInstitution());
        }

        // Başlangıç yılı yoksa (doçentlik gibi) tek yıl yazılır
        private static String years(Integer start, Integer end) {
            return start == null ? end.toString() : start + " – " + end;
        }
    }

    public record Publication(String title, String authors, String journal, int year) {

        static Publication from(DoctorPublication p) {
            return new Publication(p.getTitle(), p.getAuthors(), p.getJournal(), p.getYear());
        }
    }

    public record WorkingDay(String day, String hours) {

        static WorkingDay from(DoctorSchedule s) {
            // MONDAY → "Pazartesi"
            String day = s.getDayOfWeek().getDisplayName(TextStyle.FULL, TURKISH);
            return new WorkingDay(day, s.getStartTime() + " – " + s.getEndTime());
        }
    }

    public static DoctorProfileDto from(Doctor doctor, LocalDate today) {
        Integer years = doctor.getCareerStartYear() == null
                ? null
                : today.getYear() - doctor.getCareerStartYear();

        return new DoctorProfileDto(
                doctor.getId(),
                doctor.getDisplayName(),
                doctor.getInitials(),
                doctor.getDepartment().getId(),
                doctor.getDepartment().getName(),
                doctor.getRoomNumber(),
                years,
                doctor.getBiography(),
                List.copyOf(doctor.getExpertiseAreas()),
                doctor.getEducations().stream().map(Period::from).toList(),
                doctor.getExperiences().stream().map(Period::from).toList(),
                doctor.getPublications().stream().map(Publication::from).toList(),
                List.copyOf(doctor.getMemberships()),
                List.copyOf(doctor.getLanguages()),
                // Takvim tablosunda sıra yok; pazartesiden cumaya diziyoruz
                doctor.getSchedules().stream()
                        .sorted(Comparator.comparing(DoctorSchedule::getDayOfWeek))
                        .map(WorkingDay::from)
                        .toList());
    }
}
