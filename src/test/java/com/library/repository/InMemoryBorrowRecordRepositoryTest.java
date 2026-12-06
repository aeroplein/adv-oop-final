package com.library.repository;

import com.library.model.BorrowRecord;
import com.library.repository.memory.InMemoryBorrowRecordRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryBorrowRecordRepositoryTest {
    @Test
    void countsActiveLoansAndKeepsRepeatedBorrowingHistory() {
        var repository = new InMemoryBorrowRecordRepository();
        var start = LocalDate.of(2026, 12, 1);
        var first = new BorrowRecord("B1", "M1", start, start.plusDays(14));
        repository.save("L1", first);
        repository.save("L1", first.withReturnDate(start.plusDays(10)));
        var second = new BorrowRecord("B1", "M1", start.plusDays(20), start.plusDays(34));
        repository.save("L2", second);
        repository.save("L3", new BorrowRecord("B2", "M2", start, start.plusDays(14)));

        assertEquals(1, repository.countActiveByMemberId("M1"));
        assertFalse(repository.findById("L1").orElseThrow().isActive());
        assertEquals(second, repository.findById("L2").orElseThrow());
        assertTrue(repository.findById("missing").isEmpty());
        assertEquals(0, repository.countActiveByMemberId("missing"));
    }
}
