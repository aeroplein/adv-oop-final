package com.library.strategy;

import com.library.exception.FineCalculationException;

import java.math.BigDecimal;

public final class StudentMemberFineStrategy implements FineStrategy {
    private final BigDecimal dailyRate;

    public StudentMemberFineStrategy(BigDecimal dailyRate) {
        if (dailyRate == null || dailyRate.signum() < 0) {
            throw new FineCalculationException("Daily rate must be present and nonnegative");
        }
        this.dailyRate = dailyRate;
    }

    @Override
    public BigDecimal calculate(long overdueDays) {
        if (overdueDays < 0) {
            throw new FineCalculationException("Overdue days must be nonnegative");
        }
        return dailyRate.multiply(BigDecimal.valueOf(overdueDays));
    }
}
