package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;
import com.library.validation.LibraryInput;

public record Magazine(String id, String title, ItemStatus status, boolean referenceOnly) implements LibraryItem {
    public Magazine {
        id = LibraryInput.requirePresent(id, "id").strip();
        LibraryInput.requirePresent(title, "title");
        LibraryInput.requirePresent(status, "status");
    }

    @Override
    public ItemType type() {
        return ItemType.MAGAZINE;
    }

    @Override
    public Magazine withStatus(ItemStatus newStatus) {
        return new Magazine(id, title, newStatus, referenceOnly);
    }
}
