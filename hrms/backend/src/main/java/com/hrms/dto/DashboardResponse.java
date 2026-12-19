package com.hrms.dto;

import java.util.List;

public record DashboardResponse(
        long totalEmployees,
        long departments,
        long pendingLeaves,
        long onLeaveToday,
        List<DepartmentCount> headcount) {

    public record DepartmentCount(String department, long count) {
    }
}
