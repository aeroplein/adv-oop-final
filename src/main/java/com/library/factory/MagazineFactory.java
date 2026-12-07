package com.library.factory;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.model.enums.ItemStatus;

public final class MagazineFactory extends LibraryItemFactory {
    @Override
    protected LibraryItem createItem(LibraryItemRequest request) {
        if (request.author().isPresent()) {
            throw new InvalidLibraryInputException("Magazine does not accept an author");
        }
        return new Magazine(request.id(), request.title(), ItemStatus.AVAILABLE, request.referenceOnly());
    }
}
