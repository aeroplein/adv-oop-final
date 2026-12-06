package com.library.contract;

import com.library.model.BorrowRecord;

import java.time.LocalDate;

public interface Borrowable {
    BorrowRecord borrow(String itemId, String memberId, LocalDate borrowedOn);

    BorrowRecord returnItem(String itemId, String memberId, LocalDate returnedOn);
}
