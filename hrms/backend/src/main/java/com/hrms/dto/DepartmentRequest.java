package com.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank(message = "Departman adı zorunludur")
        @Size(max = 100, message = "En fazla 100 karakter") String name,
        @Size(max = 255, message = "En fazla 255 karakter") String description) {
}
