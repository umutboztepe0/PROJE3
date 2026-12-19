package com.hrms.dto;

public record LeaveBalanceResponse(int year, int entitlement, int used, int pending, int remaining) {
}
