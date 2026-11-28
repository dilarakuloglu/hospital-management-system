package com.hospital.dto;

import com.hospital.entity.Appointment;
import com.hospital.entity.Review;
import com.hospital.entity.User;

import java.time.LocalDate;
import java.util.List;

// Değerlendirmelerim ekranı: özet, 5'ten 1'e puan dağılımı ve yorumlar
public record DoctorReviewsDto(Double averageRating, int reviewCount,
                               List<RatingCount> distribution, List<Item> reviews) {

    public record RatingCount(int rating, long count) {
    }

    // Hastanın adı açık yazılmaz, sadece baş harfleri: "Deniz Arslan" → "D. A."
    public record Item(int rating, String comment, String patientInitials, LocalDate visitDate, String complaint) {

        public static Item from(Review review) {
            Appointment appointment = review.getAppointment();
            User user = appointment.getPatient().getUser();
            String initials = user.getFirstName().charAt(0) + ". " + user.getLastName().charAt(0) + ".";
            return new Item(review.getRating(), review.getComment(), initials,
                    appointment.getDate(), appointment.getComplaint());
        }
    }
}
