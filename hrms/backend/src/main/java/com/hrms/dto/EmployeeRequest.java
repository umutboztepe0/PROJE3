package com.hrms.dto;

import com.hrms.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Personel oluşturma/güncelleme isteği.
 * username/password/role yalnızca oluşturmada kullanılır; doluysa personel için giriş hesabı da açılır.
 */
public record EmployeeRequest(
        @NotBlank(message = "Ad zorunludur") @Size(max = 60) String firstName,
        @NotBlank(message = "Soyad zorunludur") @Size(max = 60) String lastName,
        @NotBlank(message = "E-posta zorunludur") @Email(message = "Geçerli bir e-posta girin") @Size(max = 120) String email,
        @Size(max = 30) String phone,
        @Size(max = 100) String title,
        @NotNull(message = "İşe giriş tarihi zorunludur") LocalDate hireDate,
        @NotNull(message = "Brüt maaş zorunludur") @Positive(message = "Maaş pozitif olmalıdır") BigDecimal grossSalary,
        @Min(0) @Max(60) Integer annualLeaveDays,
        Long departmentId,
        Long managerId,
        @Size(min = 3, max = 60, message = "Kullanıcı adı 3-60 karakter olmalı") String username,
        @Size(min = 8, max = 100, message = "Parola en az 8 karakter olmalı") String password,
        Role role) {
}
