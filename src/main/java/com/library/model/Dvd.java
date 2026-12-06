package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;
import com.library.validation.LibraryInput;

public record Dvd(String id, String title, ItemStatus status, boolean referenceOnly) implements LibraryItem {
    public Dvd {
        LibraryInput.requirePresent(id, "id");
        LibraryInput.requirePresent(title, "title");
        LibraryInput.requirePresent(status, "status");
    }

    @Override
    public ItemType type() {
        return ItemType.DVD;
    }

    @Override
    public Dvd withStatus(ItemStatus newStatus) {
        return new Dvd(id, title, newStatus, referenceOnly);
    }
}
