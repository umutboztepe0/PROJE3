package com.hrms.dto;

import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveStatus;
import com.hrms.entity.LeaveType;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LeaveType type,
        LocalDate startDate,
        LocalDate endDate,
        int days,
        String reason,
        LeaveStatus status,
        String reviewedBy,
        String reviewNote,
        Instant createdAt) {

    public static LeaveResponse of(LeaveRequest l) {
        return new LeaveResponse(
                l.getId(),
                l.getEmployee().getId(),
                l.getEmployee().getFullName(),
                l.getType(),
                l.getStartDate(),
                l.getEndDate(),
                l.getDays(),
                l.getReason(),
                l.getStatus(),
                l.getReviewedBy(),
                l.getReviewNote(),
                l.getCreatedAt());
    }
}
