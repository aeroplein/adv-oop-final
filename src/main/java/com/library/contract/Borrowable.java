package com.library.contract;

import com.library.model.BorrowRecord;

import java.time.LocalDate;

public interface Borrowable {
    BorrowRecord borrow(String bookId, String memberId, LocalDate borrowedOn, LocalDate dueOn);

    BorrowRecord returnBook(String bookId, String memberId, LocalDate returnedOn);
}
