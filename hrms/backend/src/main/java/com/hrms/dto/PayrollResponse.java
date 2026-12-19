package com.hrms.dto;

import com.hrms.entity.Payroll;

import java.math.BigDecimal;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String employeeName,
        int year,
        int month,
        BigDecimal grossSalary,
        BigDecimal sgkEmployee,
        BigDecimal unemploymentEmployee,
        BigDecimal taxBase,
        BigDecimal incomeTax,
        BigDecimal stampTax,
        BigDecimal netSalary) {

    public static PayrollResponse of(Payroll p) {
        return new PayrollResponse(
                p.getId(),
                p.getEmployee().getId(),
                p.getEmployee().getFullName(),
                p.getPeriodYear(),
                p.getPeriodMonth(),
                p.getGrossSalary(),
                p.getSgkEmployee(),
                p.getUnemploymentEmployee(),
                p.getTaxBase(),
                p.getIncomeTax(),
                p.getStampTax(),
                p.getNetSalary());
    }
}
