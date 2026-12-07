package com.library.factory;

import com.library.model.LibraryItem;
import com.library.validation.LibraryInput;

public abstract class LibraryItemFactory {
    public final LibraryItem createAvailable(LibraryItemRequest request) {
        LibraryInput.requirePresent(request, "item request");
        return createItem(request);
    }

    protected abstract LibraryItem createItem(LibraryItemRequest request);
}
