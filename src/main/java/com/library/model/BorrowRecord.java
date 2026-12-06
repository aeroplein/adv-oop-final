package com.library.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public record BorrowRecord(String itemId, String memberId, LocalDate borrowedOn, LocalDate dueOn,
                           Optional<LocalDate> returnedOn) {
    public BorrowRecord {
        Objects.requireNonNull(itemId, "itemId");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(borrowedOn, "borrowedOn");
        Objects.requireNonNull(dueOn, "dueOn");
        Objects.requireNonNull(returnedOn, "returnedOn");
        if (dueOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Due date cannot precede the borrowing date");
        }
        if (returnedOn.isPresent() && returnedOn.get().isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Return date cannot precede the borrowing date");
        }
    }

    public BorrowRecord(String itemId, String memberId, LocalDate borrowedOn, LocalDate dueOn) {
        this(itemId, memberId, borrowedOn, dueOn, Optional.empty());
    }

    public boolean isActive() {
        return returnedOn.isEmpty();
    }

    public BorrowRecord withReturnDate(LocalDate returnDate) {
        if (!isActive()) {
            throw new IllegalStateException("Loan has already been returned");
        }
        return new BorrowRecord(itemId, memberId, borrowedOn, dueOn, Optional.of(returnDate));
    }
}
