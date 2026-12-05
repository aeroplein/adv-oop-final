package com.library.exception;

public final class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String bookId) {
        super("Book not found: " + bookId);
    }
}
