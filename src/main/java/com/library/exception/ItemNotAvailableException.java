package com.library.exception;

public final class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String itemId) {
        super("Library item is not available for borrowing: " + itemId);
    }
}
