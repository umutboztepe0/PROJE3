package com.hrms.dto;

import com.hrms.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String title,
        LocalDate hireDate,
        BigDecimal grossSalary,
        int annualLeaveDays,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName,
        boolean active) {

    /** showSalary=false ise maaş alanı null döner (yalnızca ADMIN/HR görebilir). */
    public static EmployeeResponse of(Employee e, boolean showSalary) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getTitle(),
                e.getHireDate(),
                showSalary ? e.getGrossSalary() : null,
                e.getAnnualLeaveDays(),
                e.getDepartment() != null ? e.getDepartment().getId() : null,
                e.getDepartment() != null ? e.getDepartment().getName() : null,
                e.getManager() != null ? e.getManager().getId() : null,
                e.getManager() != null ? e.getManager().getFullName() : null,
                e.isActive());
    }
}
