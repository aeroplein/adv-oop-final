package com.library.observer;

import com.library.validation.LibraryInput;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryLibraryObserver implements LibraryObserver {
    private final List<LibraryEvent> recordedEvents = new ArrayList<>();

    @Override
    public void onEvent(LibraryEvent event) {
        recordedEvents.add(LibraryInput.requirePresent(event, "event"));
    }

    public List<LibraryEvent> events() {
        return List.copyOf(recordedEvents);
    }

    public List<LibraryEvent> eventsForMember(String memberId) {
        String validMemberId = LibraryInput.requireText(memberId, "member ID").strip();
        return recordedEvents.stream()
                .filter(event -> event.memberId().equals(validMemberId))
                .toList();
    }
}
