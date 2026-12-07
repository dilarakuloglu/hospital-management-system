package com.hospital.controller.api;

import com.hospital.dto.ChangePasswordRequest;
import com.hospital.dto.MeDto;
import com.hospital.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

    private final AccountService accountService;

    public MeController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Giriş yoksa SecurityConfig 401 döner, buraya hiç gelinmez
    @GetMapping("/api/me")
    public MeDto me() {
        return accountService.me();
    }

    // Giriş yapmış her kullanıcı kendi şifresini değiştirebilir. Başarılıysa gövdesiz 204 döner
    @PutMapping("/api/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        accountService.changePassword(request);
    }
}
