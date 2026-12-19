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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String title;

    @Column(nullable = false)
    private LocalDate hireDate;

    /** Aylık brüt maaş. Yalnızca ADMIN ve HR rolleri görebilir. */
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal grossSalary;

    /** Yıllık izin hakkı (gün). */
    @Column(nullable = false)
    private int annualLeaveDays = 14;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    /** Silme işlemi mantıksaldır (soft delete). */
    @Column(nullable = false)
    private boolean active = true;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
