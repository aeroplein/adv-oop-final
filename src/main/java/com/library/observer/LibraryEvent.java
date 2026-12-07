package com.library.observer;

import com.library.validation.LibraryInput;

public record LibraryEvent(LibraryEventType type, String targetId, String memberId, String summary) {
    public LibraryEvent {
        LibraryInput.requirePresent(type, "event type");
        targetId = LibraryInput.requireText(targetId, "target ID").strip();
        memberId = LibraryInput.requireText(memberId, "member ID").strip();
        summary = LibraryInput.requireText(summary, "summary").strip();
    }
}
