package com.library.exception;

public final class BorrowRecordNotFoundException extends LibraryException {
    public BorrowRecordNotFoundException(String itemId, String memberId) {
        super("No active borrow record for item " + itemId + " and member " + memberId);
    }
}
