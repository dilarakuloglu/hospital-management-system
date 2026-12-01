package com.hospital.controller.web;

import com.hospital.dto.RegisterForm;
import com.hospital.exception.FieldException;
import com.hospital.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {

    private final RegistrationService registrationService;

    public RegisterController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String form(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    // BindingResult, @Valid'den hemen sonra gelmeli: hatalar istisna fırlatmak yerine buraya yazılır
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "register"; // aynı sayfa, girilen değerler ve hata mesajlarıyla
        }
        try {
            registrationService.registerPatient(form);
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "duplicate", e.getMessage());
            return "register";
        }
        // Post/Redirect/Get: sayfa yenilenince form ikinci kez gönderilmesin
        return "redirect:/login?registered";
    }
}
