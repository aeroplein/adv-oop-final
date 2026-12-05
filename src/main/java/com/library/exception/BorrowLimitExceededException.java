package com.library.exception;

public final class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberId) {
        super("Borrow limit reached for member: " + memberId);
    }
}
