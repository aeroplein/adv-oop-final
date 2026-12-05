package com.library.service;

import com.library.model.BorrowRecord;
import com.library.strategy.FineStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class FineService {
    private final FineStrategy strategy;

    public FineService(FineStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public BigDecimal calculate(BorrowRecord record, LocalDate returnedOn) {
        if (returnedOn.isBefore(record.borrowedOn())) {
            throw new IllegalArgumentException("Return date cannot precede the borrowing date");
        }

        long overdueDays = ChronoUnit.DAYS.between(record.dueOn(), returnedOn);
        return overdueDays > 0 ? strategy.calculate(overdueDays) : BigDecimal.ZERO;
    }
}
