package com.library.model;

import com.library.model.enums.MemberType;

import java.util.Objects;

public record Member(String id, String name, MemberType type, int borrowLimit) {
    public Member {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        if (borrowLimit < 0) {
            throw new IllegalArgumentException("Borrow limit must be nonnegative");
        }
    }
}
