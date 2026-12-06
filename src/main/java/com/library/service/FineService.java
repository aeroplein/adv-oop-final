package com.library.service;

import com.library.exception.FineCalculationException;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import com.library.model.enums.MemberType;
import com.library.strategy.FineStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public final class FineService {
    private final Map<MemberType, FineStrategy> strategies;

    public FineService(FineStrategy studentStrategy, FineStrategy facultyStrategy) {
        this.strategies = Map.of(
                MemberType.STUDENT, studentStrategy,
                MemberType.FACULTY, facultyStrategy);
    }

    public BigDecimal calculate(BorrowRecord record, Member member) {
        if (!record.memberId().equals(member.id())) {
            throw new FineCalculationException("Loan does not belong to member: " + member.id());
        }

        LocalDate returnedOn = record.returnedOn()
                .orElseThrow(() -> new FineCalculationException("Item has not been returned: " + record.itemId()));
        long overdueDays = ChronoUnit.DAYS.between(record.dueOn(), returnedOn);
        return overdueDays > 0 ? strategies.get(member.type()).calculate(overdueDays) : BigDecimal.ZERO;
    }
}
