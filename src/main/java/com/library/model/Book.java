package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;

import java.util.Objects;

public record Book(String id, String title, String author, ItemStatus status, boolean referenceOnly)
        implements LibraryItem {
    public Book {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(status, "status");
    }

    @Override
    public ItemType type() {
        return ItemType.BOOK;
    }

    @Override
    public Book withStatus(ItemStatus newStatus) {
        return new Book(id, title, author, newStatus, referenceOnly);
    }
}
