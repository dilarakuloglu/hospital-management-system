package com.hospital.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// T.C. kimlik numarası algoritması. Numaranın gerçekten birine ait olduğunu değil,
// kurala uyduğunu (yanlış yazılmadığını) kontrol eder.
public class TcNoValidator implements ConstraintValidator<ValidTcNo, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // boşluk kontrolü @NotBlank'in işi; aynı alana iki hata yazılmasın
        }
        return isValidTcNo(value);
    }

    public static boolean isValidTcNo(String tcNo) {
        // 11 hane, ilk hane 0 olamaz
        if (!tcNo.matches("[1-9]\\d{10}")) {
            return false;
        }
        int[] d = new int[11];
        for (int i = 0; i < 11; i++) {
            d[i] = tcNo.charAt(i) - '0'; // '7' - '0' = 7
        }
        int oddSum = d[0] + d[2] + d[4] + d[6] + d[8];  // 1, 3, 5, 7, 9. haneler
        int evenSum = d[1] + d[3] + d[5] + d[7];        // 2, 4, 6, 8. haneler

        // floorMod: sonuç eksi çıksa da 0-9 arasına getirir (Java'da -3 % 10 = -3 olur)
        int tenth = Math.floorMod(oddSum * 7 - evenSum, 10);
        int eleventh = (oddSum + evenSum + d[9]) % 10;

        return d[9] == tenth && d[10] == eleventh;
    }
}
