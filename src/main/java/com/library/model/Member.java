package com.library.model;

import com.library.model.enums.MemberType;

import java.util.Objects;

public record Member(String id, String name, MemberType type) {
    public Member {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
    }

    public int getBorrowLimit() {
        return type.getBorrowLimit();
    }
}
