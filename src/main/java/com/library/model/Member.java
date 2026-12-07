package com.library.model;

import com.library.model.enums.MemberType;
import com.library.validation.LibraryInput;

public record Member(String id, String name, MemberType type) {
    public Member {
        id = LibraryInput.requirePresent(id, "id").strip();
        LibraryInput.requirePresent(name, "name");
        LibraryInput.requirePresent(type, "type");
    }

    public int getBorrowLimit() {
        return type.getBorrowLimit();
    }
}
