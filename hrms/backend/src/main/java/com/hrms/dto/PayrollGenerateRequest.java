package com.hrms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PayrollGenerateRequest(
        @NotNull @Min(value = 2000, message = "Geçersiz yıl") @Max(value = 2100, message = "Geçersiz yıl") Integer year,
        @NotNull @Min(value = 1, message = "Ay 1-12 olmalı") @Max(value = 12, message = "Ay 1-12 olmalı") Integer month) {
}
