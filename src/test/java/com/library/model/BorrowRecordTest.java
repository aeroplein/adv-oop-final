package com.library.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BorrowRecordTest {
    private final LocalDate borrowedOn = LocalDate.of(2026, 12, 1);
    private final LocalDate dueOn = LocalDate.of(2026, 12, 15);
    private final BorrowRecord loan = new BorrowRecord("B1", "M1", borrowedOn, dueOn);

    @Test
    void recordingALateReturnClosesOnlyTheNewRecord() {
        LocalDate returnDate = dueOn.plusDays(1);
        BorrowRecord returnedLoan = loan.withReturnDate(returnDate);

        assertTrue(loan.isActive());
        assertFalse(returnedLoan.isActive());
        assertEquals(Optional.of(returnDate), returnedLoan.returnedOn());
        assertEquals(dueOn, returnedLoan.dueOn());
    }

    @Test
    void rejectsReturnBeforeBorrowing() {
        assertThrows(IllegalArgumentException.class, () -> loan.withReturnDate(borrowedOn.minusDays(1)));
    }

    @Test
    void rejectsReturningAnAlreadyReturnedLoan() {
        BorrowRecord returnedLoan = loan.withReturnDate(dueOn);

        assertThrows(IllegalStateException.class, () -> returnedLoan.withReturnDate(dueOn.plusDays(1)));
    }
}
