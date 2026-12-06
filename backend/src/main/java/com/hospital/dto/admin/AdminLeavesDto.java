package com.hospital.dto.admin;

import java.time.LocalDate;
import java.util.List;

// İzinler sayfası: yaklaşan/devam eden izinler ve geçmiş izinler
public record AdminLeavesDto(List<Row> current, List<Row> past) {

    // days: başlangıç ve bitiş dahil takvim günü; ongoing: bugün bu iznin içinde
    public record Row(Long id, Long doctorId, String doctorName, String departmentName, LocalDate startDate,
                      LocalDate endDate, String reason, long days, boolean ongoing) {
    }
}
