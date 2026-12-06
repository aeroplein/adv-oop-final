package com.library.strategy;

import com.library.exception.FineCalculationException;

import java.math.BigDecimal;
import java.util.Objects;

public final class FacultyMemberFineStrategy implements FineStrategy {
    private final BigDecimal dailyRate;

    public FacultyMemberFineStrategy(BigDecimal dailyRate) {
        this.dailyRate = Objects.requireNonNull(dailyRate, "dailyRate");
        if (dailyRate.signum() < 0) {
            throw new IllegalArgumentException("Daily rate must be nonnegative");
        }
    }

    @Override
    public BigDecimal calculate(long overdueDays) {
        if (overdueDays < 0) {
            throw new FineCalculationException("Overdue days must be nonnegative");
        }
        return dailyRate.multiply(BigDecimal.valueOf(overdueDays));
    }
}
