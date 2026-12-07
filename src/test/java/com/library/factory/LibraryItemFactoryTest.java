package com.library.factory;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.Book;
import com.library.model.Dvd;
import com.library.model.Magazine;
import com.library.model.enums.ItemStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryItemFactoryTest {
    private final BookFactory bookFactory = new BookFactory();
    private final DvdFactory dvdFactory = new DvdFactory();
    private final MagazineFactory magazineFactory = new MagazineFactory();

    @Test
    void bookFactoryCreatesAvailableBookWithTrimmedMetadata() {
        var request = LibraryItemRequest.forBook(" B1 ", " Clean Code ", " Robert Martin ", false);

        var created = assertInstanceOf(Book.class, bookFactory.createAvailable(request));

        assertEquals("B1", created.id());
        assertEquals("Clean Code", created.title());
        assertEquals("Robert Martin", created.author());
        assertEquals(ItemStatus.AVAILABLE, created.status());
        assertFalse(created.referenceOnly());
    }

    @Test
    void dvdFactoryCreatesAvailableDvd() {
        var request = LibraryItemRequest.forMedia("D1", "Planet Earth", false);

        var created = assertInstanceOf(Dvd.class, dvdFactory.createAvailable(request));

        assertEquals("D1", created.id());
        assertEquals("Planet Earth", created.title());
        assertEquals(ItemStatus.AVAILABLE, created.status());
        assertFalse(created.referenceOnly());
    }

    @Test
    void magazineFactoryCreatesReferenceOnlyMagazine() {
        var request = LibraryItemRequest.forMedia("M1", "Science Weekly", true);

        var created = assertInstanceOf(Magazine.class, magazineFactory.createAvailable(request));

        assertEquals("M1", created.id());
        assertEquals("Science Weekly", created.title());
        assertEquals(ItemStatus.AVAILABLE, created.status());
        assertTrue(created.referenceOnly());
    }

    @Test
    void rejectsNullRequestAcrossAllFactories() {
        for (LibraryItemFactory factory : List.of(bookFactory, dvdFactory, magazineFactory)) {
            assertThrows(InvalidLibraryInputException.class, () -> factory.createAvailable(null));
        }
    }

    @Test
    void bookFactoryRejectsRequestWithoutAuthor() {
        var mediaRequest = LibraryItemRequest.forMedia("B1", "Clean Code", false);

        assertThrows(InvalidLibraryInputException.class, () -> bookFactory.createAvailable(mediaRequest));
    }

    @Test
    void dvdFactoryRejectsRequestWithBookAuthor() {
        var bookRequest = LibraryItemRequest.forBook("D1", "Planet Earth", "Director", false);

        assertThrows(InvalidLibraryInputException.class, () -> dvdFactory.createAvailable(bookRequest));
    }

    @Test
    void magazineFactoryRejectsRequestWithBookAuthor() {
        var bookRequest = LibraryItemRequest.forBook("M1", "Science Weekly", "Editor", false);

        assertThrows(InvalidLibraryInputException.class, () -> magazineFactory.createAvailable(bookRequest));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void bookRequestRejectsBlankAuthor(String author) {
        assertThrows(InvalidLibraryInputException.class,
                () -> LibraryItemRequest.forBook("B1", "Clean Code", author, false));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void mediaRequestRejectsBlankId(String id) {
        assertThrows(InvalidLibraryInputException.class,
                () -> LibraryItemRequest.forMedia(id, "Planet Earth", false));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void mediaRequestRejectsBlankTitle(String title) {
        assertThrows(InvalidLibraryInputException.class,
                () -> LibraryItemRequest.forMedia("D1", title, false));
    }

    @Test
    void requestConstructorRejectsNullAuthorContainer() {
        assertThrows(InvalidLibraryInputException.class,
                () -> new LibraryItemRequest("D1", "Planet Earth", null, false));
    }
}
