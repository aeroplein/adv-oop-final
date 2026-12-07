package com.library.factory;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.Dvd;
import com.library.model.LibraryItem;
import com.library.model.enums.ItemStatus;

public final class DvdFactory extends LibraryItemFactory {
    @Override
    protected LibraryItem createItem(LibraryItemRequest request) {
        if (request.author().isPresent()) {
            throw new InvalidLibraryInputException("DVD does not accept an author");
        }
        return new Dvd(request.id(), request.title(), ItemStatus.AVAILABLE, request.referenceOnly());
    }
}
