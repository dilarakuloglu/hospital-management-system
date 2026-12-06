package com.hospital.controller.web.admin;

import com.hospital.dto.admin.AdminLeaveForm;
import com.hospital.exception.ConfirmationRequiredException;
import com.hospital.exception.FieldException;
import com.hospital.service.AdminLeaveService;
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

// Yönetici: bütün hekimlerin izinleri tek sayfada, izin ekleme ve silme
@Controller
@RequestMapping("/admin/izinler")
public class AdminLeaveController {

    private final AdminLeaveService leaveService;

    public AdminLeaveController(AdminLeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // ?gecmis=true: geçmiş izinler tablosu da açılır
    @GetMapping
    public String page(@RequestParam(name = "gecmis", defaultValue = "false") boolean showPast, Model model) {
        model.addAttribute("form", new AdminLeaveForm());
        return render(showPast, model);
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("form") AdminLeaveForm form, BindingResult result, Model model,
                      RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return render(false, model);
        }
        try {
            int cancelled = leaveService.add(form);
            String message = cancelled == 0 ? "İzin eklendi." : "İzin eklendi. " + cancelled + " randevu iptal edildi.";
            redirect.addFlashAttribute("message", message);
            return "redirect:/admin/izinler";
        } catch (FieldException e) {
            result.rejectValue(e.getField(), "invalid", e.getMessage());
        } catch (ConfirmationRequiredException e) {
            // Aynı form, uyarı ve onay butonuyla tekrar gösterilir
            model.addAttribute("conflicts", e.getCount());
        }
        return render(false, model);
    }

    @PostMapping("/{leaveId}/sil")
    public String delete(@PathVariable Long leaveId, RedirectAttributes redirect) {
        leaveService.delete(leaveId);
        redirect.addFlashAttribute("message", "İzin silindi.");
        return "redirect:/admin/izinler";
    }

    private String render(boolean showPast, Model model) {
        model.addAttribute("leaves", leaveService.list());
        model.addAttribute("showPast", showPast);
        model.addAttribute("doctors", leaveService.activeDoctors());
        return "admin/leaves";
    }
}
