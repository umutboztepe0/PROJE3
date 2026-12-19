package com.hrms.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaveServiceTest {

    @Test
    void fullWorkWeekIsFiveDays() {
        // 6 Ocak 2025 Pazartesi - 10 Ocak 2025 Cuma
        assertEquals(5, LeaveService.businessDays(LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 10)));
    }

    @Test
    void weekendsAreExcluded() {
        // Cuma - ertesi Pazartesi: Cuma + Pazartesi = 2 iş günü
        assertEquals(2, LeaveService.businessDays(LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 13)));
    }

    @Test
    void weekendOnlyRangeIsZero() {
        assertEquals(0, LeaveService.businessDays(LocalDate.of(2025, 1, 11), LocalDate.of(2025, 1, 12)));
    }

    @Test
    void singleWeekdayIsOneDay() {
        assertEquals(1, LeaveService.businessDays(LocalDate.of(2025, 1, 8), LocalDate.of(2025, 1, 8)));
    }
}
