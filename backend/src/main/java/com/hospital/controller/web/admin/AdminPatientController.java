package com.hospital.controller.web.admin;

import com.hospital.dto.admin.AdminPatientForm;
import com.hospital.exception.FieldException;
import com.hospital.service.AdminPatientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Yönetici: hasta listesi (arama) ve hasta detayı (kimlik bilgilerini düzeltme, randevu geçmişi)
@Controller
@RequestMapping("/admin/hastalar")
public class AdminPatientController {

    private final AdminPatientService patientService;

    public AdminPatientController(AdminPatientService patientService) {
        this.patientService = patientService;
    }

    // ?q=deniz → adında, T.C. no'sunda veya e-postasında "deniz" geçen hastalar
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String query, Model model) {
        model.addAttribute("patients", patientService.list(query));
        model.addAttribute("query", query);
        return "admin/patients";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("form", patientService.editForm(id));
        return detailPage(id, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") AdminPatientForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return detailPage(id, model);
        }
        try {
            patientService.update(id, form);
            redirect.addFlashAttribute("message", "Kimlik bilgileri kaydedildi.");
            return "redirect:/admin/hastalar/" + id;
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "invalid", e.getMessage());
            return detailPage(id, model);
        }
    }

    private String detailPage(Long id, Model model) {
        model.addAttribute("patient", patientService.detail(id));
        return "admin/patient-detail";
    }
}
