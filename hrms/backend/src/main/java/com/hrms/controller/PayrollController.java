package com.hrms.controller;

import com.hrms.dto.PayrollGenerateRequest;
import com.hrms.dto.PayrollResponse;
import com.hrms.service.PayrollService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payrolls")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public List<PayrollResponse> generate(@Valid @RequestBody PayrollGenerateRequest request) {
        return payrollService.generate(request.year(), request.month());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public List<PayrollResponse> byPeriod(@RequestParam int year, @RequestParam int month) {
        return payrollService.byPeriod(year, month);
    }

    @GetMapping("/my")
    public List<PayrollResponse> mine() {
        return payrollService.mine();
    }
}
