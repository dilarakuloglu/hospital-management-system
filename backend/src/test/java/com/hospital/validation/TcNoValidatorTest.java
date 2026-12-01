package com.hospital.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Spring'i başlatmayan, sadece algoritmayı deneyen hızlı birim testi
class TcNoValidatorTest {

    @Test
    void acceptsValidNumbers() {
        assertTrue(TcNoValidator.isValidTcNo("10000000146"));
        assertTrue(TcNoValidator.isValidTcNo("12345678950"));
    }

    @Test
    void rejectsWrongCheckDigits() {
        assertFalse(TcNoValidator.isValidTcNo("10000000147")); // 11. hane yanlış
        assertFalse(TcNoValidator.isValidTcNo("10000000136")); // 10. hane yanlış
    }

    @Test
    void rejectsWrongFormat() {
        assertFalse(TcNoValidator.isValidTcNo("01234567890")); // 0 ile başlıyor
        assertFalse(TcNoValidator.isValidTcNo("1234567895"));  // 10 hane
        assertFalse(TcNoValidator.isValidTcNo("1234567895a")); // harf var
    }
}
