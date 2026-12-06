package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;

import java.util.Objects;

public record Magazine(String id, String title, ItemStatus status, boolean referenceOnly) implements LibraryItem {
    public Magazine {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(status, "status");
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
