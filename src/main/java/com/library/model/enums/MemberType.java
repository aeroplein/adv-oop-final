package com.library.model.enums;

public enum MemberType {
    STUDENT(3),
    FACULTY(5);

    private final int borrowLimit;

    MemberType(int borrowLimit) {
        this.borrowLimit = borrowLimit;
    }

    public int getBorrowLimit() {
        return borrowLimit;
    }
}
