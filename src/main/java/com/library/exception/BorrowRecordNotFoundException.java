package com.library.exception;

public final class BorrowRecordNotFoundException extends LibraryException {
    public BorrowRecordNotFoundException(String bookId) {
        super("No active borrow record for this book and member: " + bookId);
    }
}
