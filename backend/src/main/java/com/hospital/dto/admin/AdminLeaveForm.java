package com.hospital.dto.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// İzinler sayfasındaki form: hekim sayfasındaki izin formu + hangi hekim
@Getter
@Setter
public class AdminLeaveForm extends LeaveForm {

    @NotNull(message = "Hekim seçin")
    private Long doctorId;
}
