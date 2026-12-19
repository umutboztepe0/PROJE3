package com.hrms.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Kullanıcı adı zorunludur") String username,
        @NotBlank(message = "Parola zorunludur") String password) {
}
