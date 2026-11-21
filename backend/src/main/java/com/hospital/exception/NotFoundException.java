package com.hospital.exception;

// İstenen kayıt bulunamadığında fırlatılır → HTTP 404.
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String entity, Long id) {
        return new NotFoundException(entity + " bulunamadı (id=" + id + ")");
    }
}
