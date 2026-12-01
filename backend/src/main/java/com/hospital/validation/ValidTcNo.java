package com.hospital.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Kendi doğrulama anotasyonumuz: alanın geçerli bir T.C. kimlik numarası olduğunu kontrol eder.
// Asıl kontrolü TcNoValidator yapar (@Constraint ile bağlanır).
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TcNoValidator.class)
public @interface ValidTcNo {

    String message() default "Geçerli bir T.C. kimlik numarası girin";

    // Bean Validation her anotasyonda bu iki alanı ister; projede kullanmıyoruz
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
