package com.hospital.exception;

import lombok.Getter;

// Formdaki belirli bir alana ait iş kuralı hatası (ör. "bu e-posta zaten kayıtlı").
// Controller bunu yakalayıp hatayı o alanın altına yazar.
@Getter
public class FieldException extends RuntimeException {

    private final String field;

    public FieldException(String field, String message) {
        super(message);
        this.field = field;
    }
}
