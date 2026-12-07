package com.library.factory;

import com.library.validation.LibraryInput;

import java.util.Optional;

public record LibraryItemRequest(String id, String title, Optional<String> author, boolean referenceOnly) {
    public LibraryItemRequest {
        id = LibraryInput.requireText(id, "item ID").strip();
        title = LibraryInput.requireText(title, "title").strip();
        LibraryInput.requirePresent(author, "author");
        if (author.isPresent()) {
            author = Optional.of(LibraryInput.requireText(author.get(), "author").strip());
        }
    }

    public static LibraryItemRequest forBook(String id, String title, String author, boolean referenceOnly) {
        String validAuthor = LibraryInput.requireText(author, "author");
        return new LibraryItemRequest(id, title, Optional.of(validAuthor), referenceOnly);
    }

    public static LibraryItemRequest forMedia(String id, String title, boolean referenceOnly) {
        return new LibraryItemRequest(id, title, Optional.empty(), referenceOnly);
    }
}
