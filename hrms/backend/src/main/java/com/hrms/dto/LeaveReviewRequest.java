package com.hrms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeaveReviewRequest(
        @NotNull(message = "Karar zorunludur") Boolean approve,
        @Size(max = 500, message = "En fazla 500 karakter") String note) {
}
