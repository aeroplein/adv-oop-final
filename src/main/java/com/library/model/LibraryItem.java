package com.library.model;

import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;

public interface LibraryItem {
    String id();
    String title();
    ItemStatus status();
    ItemType type();
    boolean referenceOnly();
    LibraryItem withStatus(ItemStatus newStatus);
}
