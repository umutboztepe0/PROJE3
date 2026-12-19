package com.hrms.dto;

import com.hrms.entity.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LeaveCreateRequest(
        @NotNull(message = "İzin türü zorunludur") LeaveType type,
        @NotNull(message = "Başlangıç tarihi zorunludur") LocalDate startDate,
        @NotNull(message = "Bitiş tarihi zorunludur") LocalDate endDate,
        @Size(max = 500, message = "En fazla 500 karakter") String reason) {
}
