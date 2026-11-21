package com.hospital.exception;

// İş kuralı ihlali (ör. dolu saate randevu) → HTTP 400.
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
