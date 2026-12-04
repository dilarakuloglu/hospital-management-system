package com.hospital.dto.admin;

import java.util.Locale;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Yeni hekim: düzenleme formundaki alanlar + hesap bilgileri (ad, e-posta, geçici şifre)
@Getter
@Setter
public class NewDoctorForm extends DoctorForm {

    @NotBlank(message = "Ad boş olamaz")
    @Size(max = 60, message = "En fazla 60 karakter")
    private String firstName;

    @NotBlank(message = "Soyad boş olamaz")
    @Size(max = 60, message = "En fazla 60 karakter")
    private String lastName;

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi girin")
    @Size(max = 120, message = "En fazla 120 karakter")
    private String email;

    // Kayıt formundaki şifre kuralının aynısı
    @NotBlank(message = "Geçici şifre boş olamaz")
    @Pattern(regexp = "^$|(?=.*[A-Za-zÇĞİÖŞÜçğıöşü])(?=.*\\d).{8,}",
            message = "En az 8 karakter, en az bir harf ve bir rakam")
    private String password;

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
