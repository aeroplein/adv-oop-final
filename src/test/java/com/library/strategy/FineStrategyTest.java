package com.library.strategy;

import com.library.exception.FineCalculationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FineStrategyTest {
    @Test
    void studentStrategyRejectsNegativeOverdueDays() {
        var strategy = new StudentMemberFineStrategy(new BigDecimal("2.50"));
        assertThrows(FineCalculationException.class, () -> strategy.calculate(-1));
    }

    @Test
    void facultyStrategyRejectsNegativeOverdueDays() {
        var strategy = new FacultyMemberFineStrategy(BigDecimal.ONE);
        assertThrows(FineCalculationException.class, () -> strategy.calculate(-1));
    }
}
