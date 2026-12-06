package com.library.repository;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.Book;
import com.library.model.Dvd;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.model.enums.ItemStatus;
import com.library.repository.memory.InMemoryItemRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryItemRepositoryTest {
    private final InMemoryItemRepository catalog = new InMemoryItemRepository();
    private final Book book = new Book("B1", "Clean Code", "Robert Martin", ItemStatus.AVAILABLE, false);
    private final Dvd dvd = new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false);
    private final Magazine magazine = new Magazine("M1", "Science Today", ItemStatus.AVAILABLE, false);

    @Test
    void findsEachMaterialInTheSameCatalogWithItsOwnLoanPeriod() {
        catalog.save(book);
        catalog.save(dvd);
        catalog.save(magazine);

        assertEquals(14, catalog.findById("B1").orElseThrow().type().loanPeriodDays());
        assertEquals(7, catalog.findById("D1").orElseThrow().type().loanPeriodDays());
        assertEquals(3, catalog.findById("M1").orElseThrow().type().loanPeriodDays());
    }

    @Test
    void savesStatusChangesUnderTheSameMaterialId() {
        for (LibraryItem item : List.of(book, dvd, magazine)) {
            catalog.save(item);
            catalog.save(item.withStatus(ItemStatus.BORROWED));

            assertEquals(ItemStatus.BORROWED, catalog.findById(item.id()).orElseThrow().status());
            assertEquals(ItemStatus.AVAILABLE, item.status());
        }
    }

    @Test
    void returnsAnEmptyResultForAnUnknownId() {
        assertTrue(catalog.findById("missing").isEmpty());
    }

    @Test
    void searchesAllTitlesAndStillFindsBooksByAuthor() {
        catalog.save(book);
        catalog.save(dvd);
        catalog.save(magazine);

        assertEquals(List.of(book), catalog.search("  MARTIN "));
        assertEquals(List.of(dvd), catalog.search("planet"));
        assertEquals(List.of(magazine), catalog.search("science"));
    }

    @Test
    void rejectsBlankSearchQueries() {
        assertThrows(InvalidLibraryInputException.class, () -> catalog.search("   "));
    }
}
