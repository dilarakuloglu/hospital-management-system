package com.hospital.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// Hekim detayındaki düzenleme formu. Yeni hekim formu bunu genişletir (NewDoctorForm)
@Getter
@Setter
public class DoctorForm {

    public static final List<String> TITLES = List.of("Uzm. Dr.", "Op. Dr.", "Doç. Dr.", "Prof. Dr.");
    public static final List<Integer> SLOT_MINUTES = List.of(10, 15, 20, 30);

    @NotNull(message = "Unvan seçin")
    @Pattern(regexp = "Uzm\\. Dr\\.|Op\\. Dr\\.|Doç\\. Dr\\.|Prof\\. Dr\\.", message = "Unvan seçin")
    private String title;

    @NotNull(message = "Bölüm seçin")
    private Long departmentId;

    @NotBlank(message = "Oda numarası boş olamaz")
    @Size(max = 10, message = "En fazla 10 karakter")
    private String roomNumber;

    @NotNull(message = "Randevu süresi seçin")
    private Integer slotMinutes;

    @Valid
    private List<ScheduleRow> schedule = new ArrayList<>();

    // Kaydetmek bazı randevuları iptal edecekse, yönetici ikinci kez "onaylıyorum" diye gönderir
    private boolean confirm;

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber == null ? null : roomNumber.trim();
    }
}
