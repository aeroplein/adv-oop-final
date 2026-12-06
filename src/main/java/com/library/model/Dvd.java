package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;

import java.util.Objects;

public record Dvd(String id, String title, ItemStatus status, boolean referenceOnly) implements LibraryItem {
    public Dvd {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(status, "status");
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
