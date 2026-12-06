package com.library.repository;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.BorrowRecord;
import com.library.model.Dvd;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.MemberType;
import com.library.repository.memory.InMemoryBorrowRecordRepository;
import com.library.repository.memory.InMemoryItemRepository;
import com.library.repository.memory.InMemoryMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryInputTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidOperations")
    void rejectsMalformedInputWithAnExplanation(String operation, String message, Executable call) {
        var error = assertThrows(InvalidLibraryInputException.class, call);
        assertEquals(message, error.getMessage());
    }

    static Stream<Arguments> invalidOperations() {
        var items = new InMemoryItemRepository();
        var members = new InMemoryMemberRepository();
        var loans = new InMemoryBorrowRecordRepository();
        var start = LocalDate.of(2026, 12, 1);
        var loan = new BorrowRecord("D1", "M1", start, start.plusDays(7));
        return Stream.of(
                invalid("Save missing item", "Item is required", () -> items.save(null)),
                invalid("Save item with blank ID", "item ID must not be blank",
                        () -> items.save(new Dvd(" ", "Film", ItemStatus.AVAILABLE, false))),
                invalid("Find item without ID", "item ID must not be blank", () -> items.findById(null)),
                invalid("Search without query", "Search query must not be blank", () -> items.search(null)),
                invalid("Save missing member", "Member is required", () -> members.save(null)),
                invalid("Save member with blank ID", "member ID must not be blank",
                        () -> members.save(new Member(" ", "Ada", MemberType.STUDENT))),
                invalid("Find member without ID", "member ID must not be blank", () -> members.findById(null)),
                invalid("Save missing loan", "Loan record is required", () -> loans.save("L1", null)),
                invalid("Save loan with blank ID", "loan ID must not be blank", () -> loans.save(" ", loan)),
                invalid("Find loan without ID", "loan ID must not be blank", () -> loans.findById(null)),
                invalid("Find active loan without item ID", "item ID must not be blank",
                        () -> loans.findActiveLoanId(null, "M1")),
                invalid("Find active loan without member ID", "member ID must not be blank",
                        () -> loans.findActiveLoanId("D1", " ")),
                invalid("Count loans without member ID", "member ID must not be blank",
                        () -> loans.countActiveByMemberId(null)));
    }

    @Test
    void searchReturnsAnEmptyListWhenNoTitleOrAuthorMatches() {
        var items = new InMemoryItemRepository();
        items.save(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false));

        assertTrue(items.search("Jazz").isEmpty());
    }

    private static Arguments invalid(String operation, String message, Executable call) {
        return Arguments.of(operation, message, call);
    }
}
