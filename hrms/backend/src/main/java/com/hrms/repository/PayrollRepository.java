package com.hrms.repository;

import com.hrms.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    boolean existsByEmployeeIdAndPeriodYearAndPeriodMonth(Long employeeId, int year, int month);

    List<Payroll> findByPeriodYearAndPeriodMonthOrderByEmployeeLastNameAsc(int year, int month);

    List<Payroll> findByEmployeeIdOrderByPeriodYearDescPeriodMonthDesc(Long employeeId);

    /** Kümülatif gelir vergisi matrahı için yıl başından önceki aylara ait matrah toplamı. */
    @Query("""
            select coalesce(sum(p.taxBase), 0) from Payroll p
            where p.employee.id = :employeeId
              and p.periodYear = :year
              and p.periodMonth < :month
            """)
    BigDecimal sumTaxBaseBefore(@Param("employeeId") Long employeeId,
                                @Param("year") int year,
                                @Param("month") int month);
}
