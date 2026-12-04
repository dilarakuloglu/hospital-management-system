package com.hospital.dto.admin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class LeaveForm {

    @NotNull(message = "Başlangıç tarihi seçin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Bitiş tarihi seçin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Size(max = 200, message = "En fazla 200 karakter")
    private String reason;

    // İzin günlerinde randevu varsa: "izni ekle ve randevuları iptal et" onayı
    private boolean confirm;
}
