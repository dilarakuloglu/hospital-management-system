package com.hospital.controller.api;

import com.hospital.dto.MeDto;
import com.hospital.service.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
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
}
