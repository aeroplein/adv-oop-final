package com.library.observer;

import com.library.exception.InvalidLibraryInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryLibraryObserverTest {
    @Test
    void recordsEventsInOrderAndFiltersByMemberId() {
        var observer = new InMemoryLibraryObserver();
        var first = new LibraryEvent(LibraryEventType.ITEM_BORROWED, "D1", "S1", "Borrowed D1");
        var second = new LibraryEvent(LibraryEventType.ITEM_BORROWED, "B1", "F1", "Borrowed B1");
        var third = new LibraryEvent(LibraryEventType.ITEM_RETURNED, "D1", "S1", "Returned D1");

        observer.onEvent(first);
        observer.onEvent(second);
        observer.onEvent(third);

        assertEquals(List.of(first, second, third), observer.events());
        assertEquals(List.of(first, third), observer.eventsForMember(" S1 "));
        assertTrue(observer.eventsForMember("missing").isEmpty());
    }

    @Test
    void rejectsNullEvent() {
        var observer = new InMemoryLibraryObserver();

        assertThrows(InvalidLibraryInputException.class, () -> observer.onEvent(null));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsBlankMemberIdWhenFilteringEvents(String memberId) {
        var observer = new InMemoryLibraryObserver();

        assertThrows(InvalidLibraryInputException.class, () -> observer.eventsForMember(memberId));
    }

    @Test
    void eventRejectsMissingType() {
        assertThrows(InvalidLibraryInputException.class,
                () -> new LibraryEvent(null, "D1", "S1", "Borrowed D1"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void eventRejectsBlankSummary(String summary) {
        assertThrows(InvalidLibraryInputException.class,
                () -> new LibraryEvent(LibraryEventType.ITEM_BORROWED, "D1", "S1", summary));
    }
}
