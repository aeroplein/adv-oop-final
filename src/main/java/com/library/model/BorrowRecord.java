package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

public record BorrowRecord(String bookId, String memberId, LocalDate borrowedOn, LocalDate dueOn) {
    public BorrowRecord {
        Objects.requireNonNull(bookId, "bookId");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(borrowedOn, "borrowedOn");
        Objects.requireNonNull(dueOn, "dueOn");
        if (dueOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Due date cannot precede the borrowing date");
        }
    }
}
