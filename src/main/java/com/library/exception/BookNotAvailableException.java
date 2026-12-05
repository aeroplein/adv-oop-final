package com.library.exception;

public final class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String bookId) {
        super("Book is not available for borrowing: " + bookId);
    }
}
