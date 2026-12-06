package com.library.model;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.ItemType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LibraryItemTest {
    @ParameterizedTest(name = "{1}")
    @MethodSource("items")
    void changingStatusKeepsTheOriginalItemUnchanged(LibraryItem item, ItemType type) {
        var changed = item.withStatus(ItemStatus.BORROWED);

        assertEquals(ItemStatus.AVAILABLE, item.status());
        assertEquals(ItemStatus.BORROWED, changed.status());
        assertEquals(item.id(), changed.id());
        assertEquals(item.title(), changed.title());
        assertEquals(item.referenceOnly(), changed.referenceOnly());
        assertEquals(type, changed.type());
        if (item instanceof Book book) {
            assertEquals(book.author(), assertInstanceOf(Book.class, changed).author());
        }
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("items")
    void rejectsAMissingStatus(LibraryItem item, ItemType type) {
        var error = assertThrows(InvalidLibraryInputException.class, () -> item.withStatus(null));
        assertEquals("status is required", error.getMessage());
    }

    static Stream<Arguments> items() {
        return Stream.of(
                Arguments.of(new Book("B1", "Java", "Ada", ItemStatus.AVAILABLE, true), ItemType.BOOK),
                Arguments.of(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false), ItemType.DVD),
                Arguments.of(new Magazine("M1", "Science", ItemStatus.AVAILABLE, false), ItemType.MAGAZINE));
    }
}
