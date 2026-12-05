package com.library.strategy;

import java.math.BigDecimal;
import java.util.Objects;

public final class StudentMemberFineStrategy implements FineStrategy {
    private final BigDecimal dailyRate;

    public StudentMemberFineStrategy(BigDecimal dailyRate) {
        this.dailyRate = Objects.requireNonNull(dailyRate, "dailyRate");
        if (dailyRate.signum() < 0) {
            throw new IllegalArgumentException("Daily rate must be nonnegative");
        }
    }

    @Override
    public BigDecimal calculate(long overdueDays) {
        return dailyRate.multiply(BigDecimal.valueOf(overdueDays));
    }
}
