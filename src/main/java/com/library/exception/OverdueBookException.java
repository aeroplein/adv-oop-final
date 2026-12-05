package com.library.exception;

public final class OverdueBookException extends LibraryException {
    public OverdueBookException(String bookId) {
        super("Book is overdue: " + bookId);
    }
}
