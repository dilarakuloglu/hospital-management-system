package com.hospital.config;

import java.util.List;

// seed/doctor-profiles.json dosyasındaki bir hekimin özgeçmişi.
// Alan adları JSON'daki anahtarlarla aynı; Jackson eşleştirmeyi buna göre yapar.
public record DoctorProfileSeed(
        String email,
        Integer careerStartYear,
        String biography,
        List<String> expertiseAreas,
        List<Education> educations,
        List<Experience> experiences,
        List<Publication> publications,
        List<String> memberships,
        List<String> languages) {

    public record Education(String degree, String institution, Integer startYear, Integer endYear) {
    }

    public record Experience(String position, String institution, Integer startYear, Integer endYear) {
    }

    public record Publication(String title, String authors, String journal, Integer year) {
    }
}
