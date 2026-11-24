package com.hospital.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Thymeleaf sayfalarındaki hataları JSON yerine HTML hata sayfasına çevirir
// (API'nin hataları ApiExceptionHandler'da)
@ControllerAdvice(basePackages = "com.hospital.controller.web")
public class WebExceptionHandler {

    // /hekimler/999 → hekim yok
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Model model) {
        model.addAttribute("notFoundMessage", "Aradığınız hekim bulunamadı.");
        return "error/404";
    }

    // /hekimler/abc → id sayıya çevrilemedi; kullanıcı için bu da "böyle bir sayfa yok" demek
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleBadId() {
        return "error/404";
    }
}
