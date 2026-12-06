package com.library.validation;

import com.library.exception.InvalidLibraryInputException;

public final class LibraryInput {
    private LibraryInput() {}

    public static <T> T requirePresent(T value, String name) {
        if (value == null) {
            throw new InvalidLibraryInputException(name + " is required");
        }
        return value;
    }

    public static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new InvalidLibraryInputException(name + " must not be blank");
        }
        return value;
    }
}
