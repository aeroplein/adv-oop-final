package com.library.model;

import org.junit.jupiter.api.Test;
import com.library.exception.InvalidLoanDateException;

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
    void rejectsDueDateBeforeBorrowing() {
        assertThrows(InvalidLoanDateException.class,
                () -> new BorrowRecord("B1", "M1", borrowedOn, borrowedOn.minusDays(1)));
    }

    @Test
    void rejectsMissingDueDate() {
        assertThrows(InvalidLoanDateException.class,
                () -> new BorrowRecord("B1", "M1", borrowedOn, null));
    }

    @Test
    void rejectsReturnBeforeBorrowing() {
        assertThrows(InvalidLoanDateException.class, () -> loan.withReturnDate(borrowedOn.minusDays(1)));
    }

    @Test
    void rejectsReturningAnAlreadyReturnedLoan() {
        BorrowRecord returnedLoan = loan.withReturnDate(dueOn);

        assertThrows(InvalidLoanDateException.class, () -> returnedLoan.withReturnDate(dueOn.plusDays(1)));
    }
}
