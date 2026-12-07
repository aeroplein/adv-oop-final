package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;
import com.library.validation.LibraryInput;

public record Book(String id, String title, String author, ItemStatus status, boolean referenceOnly)
        implements LibraryItem {
    public Book {
        id = LibraryInput.requirePresent(id, "id").strip();
        LibraryInput.requirePresent(title, "title");
        LibraryInput.requirePresent(author, "author");
        LibraryInput.requirePresent(status, "status");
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
