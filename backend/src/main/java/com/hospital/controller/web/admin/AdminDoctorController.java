package com.hospital.controller.web.admin;

import com.hospital.dto.admin.DoctorForm;
import com.hospital.dto.admin.LeaveForm;
import com.hospital.dto.admin.NewDoctorForm;
import com.hospital.exception.ConfirmationRequiredException;
import com.hospital.exception.FieldException;
import com.hospital.service.AdminDoctorService;
import com.hospital.service.DepartmentService;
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

// Yönetici: hekim listesi, yeni hekim, hekim detayı (bilgiler, çalışma saatleri, izinler, aktif/pasif)
@Controller
@RequestMapping("/admin/hekimler")
public class AdminDoctorController {

    private final AdminDoctorService doctorService;
    private final DepartmentService departmentService;

    public AdminDoctorController(AdminDoctorService doctorService, DepartmentService departmentService) {
        this.doctorService = doctorService;
        this.departmentService = departmentService;
    }

    // Formlardaki açılır listeler. Bu controller'ın her sayfasında modele eklenir
    @ModelAttribute
    public void selectOptions(Model model) {
        model.addAttribute("departments", departmentService.getAll());
        model.addAttribute("titles", DoctorForm.TITLES);
        model.addAttribute("slotOptions", DoctorForm.SLOT_MINUTES);
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("doctors", doctorService.list());
        return "admin/doctors";
    }

    // ---- Yeni hekim ----

    @GetMapping("/yeni")
    public String newForm(Model model) {
        model.addAttribute("form", doctorService.newForm());
        return "admin/doctor-new";
    }

    @PostMapping("/yeni")
    public String create(@Valid @ModelAttribute("form") NewDoctorForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/doctor-new";
        }
        try {
            Long id = doctorService.create(form);
            // Flash: yönlendirmeden sonraki sayfada bir kez görünür, sonra silinir
            redirect.addFlashAttribute("message", "Hekim eklendi. Geçici şifreyi hekimle paylaşın.");
            return "redirect:/admin/hekimler/" + id;
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "invalid", e.getMessage());
            return "admin/doctor-new";
        }
    }

    // ---- Hekim detayı ----

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("form", doctorService.editForm(id));
        model.addAttribute("leaveForm", new LeaveForm());
        return detailPage(id, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") DoctorForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        model.addAttribute("leaveForm", new LeaveForm());
        if (result.hasErrors()) {
            return detailPage(id, model);
        }
        try {
            int cancelled = doctorService.update(id, form);
            redirect.addFlashAttribute("message", withCancelled("Bilgiler kaydedildi.", cancelled));
            return "redirect:/admin/hekimler/" + id;
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "invalid", e.getMessage());
        } catch (ConfirmationRequiredException e) {
            // Aynı form, uyarı ve "onaylıyorum" butonuyla tekrar gösterilir
            model.addAttribute("formConflicts", e.getCount());
        }
        return detailPage(id, model);
    }

    @PostMapping("/{id}/izinler")
    public String addLeave(@PathVariable Long id, @Valid @ModelAttribute("leaveForm") LeaveForm leaveForm,
                           BindingResult result, Model model, RedirectAttributes redirect) {
        model.addAttribute("form", doctorService.editForm(id));
        if (result.hasErrors()) {
            return detailPage(id, model);
        }
        try {
            int cancelled = doctorService.addLeave(id, leaveForm);
            redirect.addFlashAttribute("message", withCancelled("İzin eklendi.", cancelled));
            return "redirect:/admin/hekimler/" + id;
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "invalid", e.getMessage());
        } catch (ConfirmationRequiredException e) {
            model.addAttribute("leaveConflicts", e.getCount());
        }
        return detailPage(id, model);
    }

    @PostMapping("/{id}/izinler/{leaveId}/sil")
    public String deleteLeave(@PathVariable Long id, @PathVariable Long leaveId, RedirectAttributes redirect) {
        doctorService.deleteLeave(id, leaveId);
        redirect.addFlashAttribute("message", "İzin silindi.");
        return "redirect:/admin/hekimler/" + id;
    }

    @PostMapping("/{id}/durum")
    public String setEnabled(@PathVariable Long id, @RequestParam boolean enabled, RedirectAttributes redirect) {
        int cancelled = doctorService.setEnabled(id, enabled);
        String message = enabled ? "Hekim yeniden aktif." : "Hekim pasif yapıldı.";
        redirect.addFlashAttribute("message", withCancelled(message, cancelled));
        return "redirect:/admin/hekimler/" + id;
    }

    private String detailPage(Long id, Model model) {
        model.addAttribute("doctor", doctorService.detail(id));
        return "admin/doctor-detail";
    }

    private static String withCancelled(String message, int cancelled) {
        return cancelled == 0 ? message : message + " " + cancelled + " randevu iptal edildi.";
    }
}
