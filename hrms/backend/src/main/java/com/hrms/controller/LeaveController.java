package com.hrms.controller;

import com.hrms.dto.LeaveBalanceResponse;
import com.hrms.dto.LeaveCreateRequest;
import com.hrms.dto.LeaveResponse;
import com.hrms.dto.LeaveReviewRequest;
import com.hrms.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse create(@Valid @RequestBody LeaveCreateRequest request) {
        return leaveService.create(request);
    }

    @GetMapping("/my")
    public List<LeaveResponse> my() {
        return leaveService.myRequests();
    }

    @GetMapping("/balance")
    public LeaveBalanceResponse balance(@RequestParam(required = false) Integer year) {
        return leaveService.myBalance(year);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public List<LeaveResponse> pending() {
        return leaveService.pending();
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")
    public LeaveResponse review(@PathVariable Long id, @Valid @RequestBody LeaveReviewRequest request) {
        return leaveService.review(id, request);
    }

    @PostMapping("/{id}/cancel")
    public LeaveResponse cancel(@PathVariable Long id) {
        return leaveService.cancel(id);
    }
}
