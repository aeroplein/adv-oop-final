package com.library.model;

import com.library.model.enums.BookStatus;

import java.util.Objects;

public record Book(String id, String title, String author, BookStatus status, boolean referenceOnly) {
    public Book {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(status, "status");
    }

    public Book withStatus(BookStatus newStatus) {
        return new Book(id, title, author, newStatus, referenceOnly);
    }
}
