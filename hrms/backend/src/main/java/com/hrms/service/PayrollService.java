package com.hrms.service;

import com.hrms.dto.PayrollResponse;
import com.hrms.entity.Employee;
import com.hrms.entity.Payroll;
import com.hrms.exception.BusinessException;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.PayrollRepository;
import com.hrms.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final PayrollCalculator calculator;
    private final CurrentUser currentUser;

    public PayrollService(PayrollRepository payrollRepository,
                          EmployeeRepository employeeRepository,
                          PayrollCalculator calculator,
                          CurrentUser currentUser) {
        this.payrollRepository = payrollRepository;
        this.employeeRepository = employeeRepository;
        this.calculator = calculator;
        this.currentUser = currentUser;
    }

    /**
     * Seçilen dönem için aktif tüm personelin bordrosunu üretir. İşlem tekrarlanabilir (idempotent):
     * dönemi daha önce üretilmiş personel atlanır. Dönemin tüm bordroları döner.
     */
    @Transactional
    public List<PayrollResponse> generate(int year, int month) {
        LocalDate periodEnd;
        try {
            periodEnd = YearMonth.of(year, month).atEndOfMonth();
        } catch (java.time.DateTimeException ex) {
            throw new BusinessException("Geçersiz dönem");
        }

        for (Employee e : employeeRepository.findByActiveTrue()) {
            if (e.getHireDate().isAfter(periodEnd)) {
                continue;
            }
            if (payrollRepository.existsByEmployeeIdAndPeriodYearAndPeriodMonth(e.getId(), year, month)) {
                continue;
            }
            BigDecimal cumulativePrev = payrollRepository.sumTaxBaseBefore(e.getId(), year, month);
            PayrollCalculator.Result result = calculator.calculate(e.getGrossSalary(), cumulativePrev);

            Payroll p = new Payroll();
            p.setEmployee(e);
            p.setPeriodYear(year);
            p.setPeriodMonth(month);
            p.setGrossSalary(result.gross());
            p.setSgkEmployee(result.sgkEmployee());
            p.setUnemploymentEmployee(result.unemploymentEmployee());
            p.setTaxBase(result.taxBase());
            p.setIncomeTax(result.incomeTax());
            p.setStampTax(result.stampTax());
            p.setNetSalary(result.net());
            payrollRepository.save(p);
        }
        return byPeriod(year, month);
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> byPeriod(int year, int month) {
        return payrollRepository.findByPeriodYearAndPeriodMonthOrderByEmployeeLastNameAsc(year, month)
                .stream().map(PayrollResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> mine() {
        Employee me = currentUser.get().getEmployee();
        if (me == null) {
            throw new BusinessException("Hesabınıza bağlı bir personel kaydı yok");
        }
        return payrollRepository.findByEmployeeIdOrderByPeriodYearDescPeriodMonthDesc(me.getId())
                .stream().map(PayrollResponse::of).toList();
    }
}
