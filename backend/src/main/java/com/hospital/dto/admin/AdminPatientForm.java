package com.hospital.dto.admin;

import com.hospital.entity.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Yöneticinin düzelttiği kimlik bilgileri. Kurallar kayıt formundakiyle (RegisterForm) aynı
@Getter
@Setter
public class AdminPatientForm {

    @NotBlank(message = "Ad boş olamaz")
    @Size(max = 60, message = "Ad en fazla 60 karakter olabilir")
    private String firstName;

    @NotBlank(message = "Soyad boş olamaz")
    @Size(max = 60, message = "Soyad en fazla 60 karakter olabilir")
    private String lastName;

    @NotBlank(message = "T.C. kimlik numarası boş olamaz")
    @Pattern(regexp = "(\\d{11})?", message = "T.C. kimlik numarası 11 haneli olmalı")
    private String tcNo;

    @NotNull(message = "Doğum tarihi seçilmedi")
    @Past(message = "Doğum tarihi bugünden önce olmalı")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @NotNull(message = "Cinsiyet seçilmedi")
    private Gender gender;

    public void setFirstName(String firstName) {
        this.firstName = firstName == null ? null : firstName.trim();
    }

    public void setLastName(String lastName) {
        this.lastName = lastName == null ? null : lastName.trim();
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo == null ? null : tcNo.trim();
    }
}
