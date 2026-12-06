package com.hospital.dto;

import java.util.Locale;
import com.hospital.entity.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Kayıt sayfasındaki form. Record değil sınıf: Thymeleaf hata olunca formu
// girilen değerlerle tekrar doldurmak için getter/setter kullanır.
@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "Ad boş olamaz")
    @Size(max = 60, message = "Ad en fazla 60 karakter olabilir")
    private String firstName;

    @NotBlank(message = "Soyad boş olamaz")
    @Size(max = 60, message = "Soyad en fazla 60 karakter olabilir")
    private String lastName;

    @NotBlank(message = "T.C. kimlik numarası boş olamaz")
    // "?" boş değeri de kabul eder; boşluk hatası @NotBlank'ten gelsin, aynı alana iki hata yazılmasın
    @Pattern(regexp = "(\\d{11})?", message = "T.C. kimlik numarası 11 haneli olmalı")
    private String tcNo;

    @NotNull(message = "Doğum tarihi seçilmedi")
    @Past(message = "Doğum tarihi bugünden önce olmalı")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // <input type="date"> "1995-04-12" gönderir
    private LocalDate birthDate;

    @NotNull(message = "Cinsiyet seçilmedi")
    private Gender gender;

    // "^$|": boş metin de kurala uyar sayılır; boşsa sadece @NotBlank'in mesajı görünsün (iki hata çıkmasın)
    @NotBlank(message = "Cep telefonu boş olamaz")
    @Pattern(regexp = "^$|05\\d{9}", message = "Telefon 05 ile başlayan 11 haneli olmalı")
    private String phone;

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi girin")
    @Size(max = 120, message = "E-posta en fazla 120 karakter olabilir")
    private String email;

    // (?=...) "ileriye bak": en az bir harf ve en az bir rakam olsun; .{8,} en az 8 karakter
    @NotBlank(message = "Şifre boş olamaz")
    @Pattern(regexp = "^$|(?=.*[A-Za-zÇĞİÖŞÜçğıöşü])(?=.*\\d).{8,}",
            message = "Şifre en az 8 karakter olmalı, harf ve rakam içermeli")
    private String password;

    @NotBlank(message = "Şifreyi tekrar yazın")
    private String passwordRepeat;

    // Kullanıcı "0555 111 22 33" yazabilir: boşluklar doğrulamadan önce silinir
    public void setPhone(String phone) {
        this.phone = phone == null ? null : phone.replaceAll("\\s", "");
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo == null ? null : tcNo.trim();
    }

    // E-posta büyük/küçük harf farkı gözetmez: "Deniz@..." ile "deniz@..." aynı hesap
    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
