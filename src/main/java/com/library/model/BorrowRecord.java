package com.library.model;

import com.library.exception.InvalidLoanDateException;
import com.library.validation.LibraryInput;

import java.time.LocalDate;
import java.util.Optional;

public record BorrowRecord(String itemId, String memberId, LocalDate borrowedOn, LocalDate dueOn,
                           Optional<LocalDate> returnedOn) {
    public BorrowRecord {
        itemId = LibraryInput.requireText(itemId, "item ID").strip();
        memberId = LibraryInput.requireText(memberId, "member ID").strip();
        if (borrowedOn == null || dueOn == null) {
            throw new InvalidLoanDateException("Borrowing date and due date are required");
        }
        LibraryInput.requirePresent(returnedOn, "returnedOn");
        if (dueOn.isBefore(borrowedOn)) {
            throw new InvalidLoanDateException("Due date cannot precede the borrowing date");
        }
        if (returnedOn.isPresent() && returnedOn.get().isBefore(borrowedOn)) {
            throw new InvalidLoanDateException("Return date cannot precede the borrowing date");
        }
    }

    public BorrowRecord(String itemId, String memberId, LocalDate borrowedOn, LocalDate dueOn) {
        this(itemId, memberId, borrowedOn, dueOn, Optional.empty());
    }

    public boolean isActive() {
        return returnedOn.isEmpty();
    }

    public BorrowRecord withReturnDate(LocalDate returnDate) {
        if (returnDate == null) {
            throw new InvalidLoanDateException("Return date is required");
        }
        if (!isActive()) {
            throw new InvalidLoanDateException("Loan has already been returned");
        }
        return new BorrowRecord(itemId, memberId, borrowedOn, dueOn, Optional.of(returnDate));
    }
}
