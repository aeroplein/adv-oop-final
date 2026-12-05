package com.library.exception;

public final class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String memberId) {
        super("Member not found: " + memberId);
    }
}
