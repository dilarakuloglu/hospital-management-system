package com.hospital.exception;

import lombok.Getter;

// İşlem bazı randevuları iptal edecek; yönetici onaylamadan yapılmaz. count: iptal edilecek randevu sayısı
@Getter
public class ConfirmationRequiredException extends RuntimeException {

    private final int count;

    public ConfirmationRequiredException(int count) {
        super(count + " aktif randevu iptal edilecek");
        this.count = count;
    }
}
