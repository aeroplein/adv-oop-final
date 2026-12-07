package com.library.factory;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.enums.ItemStatus;

public final class BookFactory extends LibraryItemFactory {
    @Override
    protected LibraryItem createItem(LibraryItemRequest request) {
        String author = request.author()
                .orElseThrow(() -> new InvalidLibraryInputException("Book requires an author"));
        return new Book(request.id(), request.title(), author, ItemStatus.AVAILABLE, request.referenceOnly());
    }
}
