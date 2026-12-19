package com.hrms.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayrollCalculatorTest {

    private final PayrollCalculator calculator = new PayrollCalculator();

    @Test
    void firstMonthUsesFirstBracketOnly() {
        PayrollCalculator.Result r = calculator.calculate(new BigDecimal("30000"), BigDecimal.ZERO);

        assertEquals(new BigDecimal("4200.00"), r.sgkEmployee());
        assertEquals(new BigDecimal("300.00"), r.unemploymentEmployee());
        assertEquals(new BigDecimal("25500.00"), r.taxBase());
        assertEquals(new BigDecimal("3825.00"), r.incomeTax());      // %15
        assertEquals(new BigDecimal("227.70"), r.stampTax());        // %0,759
        assertEquals(new BigDecimal("21447.30"), r.net());
    }

    @Test
    void cumulativeBaseCrossingBracketIsTaxedProgressively() {
        // Önceki aylardan 150.000 birikmiş; bu ay matrah 25.500 -> 158.000 sınırı aşılıyor
        PayrollCalculator.Result r = calculator.calculate(new BigDecimal("30000"), new BigDecimal("150000"));

        // vergi(175.500) - vergi(150.000) = 27.200 - 22.500 = 4.700
        assertEquals(new BigDecimal("4700.00"), r.incomeTax());
    }

    @Test
    void netIsAlwaysLessThanGrossAndPositive() {
        PayrollCalculator.Result r = calculator.calculate(new BigDecimal("120000"), new BigDecimal("900000"));

        assertTrue(r.net().compareTo(r.gross()) < 0);
        assertTrue(r.net().signum() > 0);
    }

    @Test
    void taxOnZeroIsZero() {
        assertEquals(0, calculator.taxOn(BigDecimal.ZERO).compareTo(BigDecimal.ZERO));
    }
}
