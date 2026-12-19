package com.hrms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payrolls",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "period_year", "period_month"}))
@Getter
@Setter
@NoArgsConstructor
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "period_year", nullable = false)
    private int periodYear;

    @Column(name = "period_month", nullable = false)
    private int periodMonth;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal grossSalary;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal sgkEmployee;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal unemploymentEmployee;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal taxBase;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal incomeTax;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal stampTax;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal netSalary;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
