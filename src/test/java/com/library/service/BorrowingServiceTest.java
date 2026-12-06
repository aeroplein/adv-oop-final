package com.library.service;

import com.library.exception.BorrowLimitExceededException;
import com.library.exception.BorrowRecordNotFoundException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Dvd;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.MemberType;
import com.library.repository.memory.InMemoryBorrowRecordRepository;
import com.library.repository.memory.InMemoryItemRepository;
import com.library.repository.memory.InMemoryMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BorrowingServiceTest {
    private final InMemoryItemRepository items = new InMemoryItemRepository();
    private final InMemoryMemberRepository members = new InMemoryMemberRepository();
    private final InMemoryBorrowRecordRepository loans = new InMemoryBorrowRecordRepository();
    private final BorrowingService service = new BorrowingService(items, members, loans);
    private final LocalDate start = LocalDate.of(2026, 12, 1);

    @BeforeEach
    void addStudentAndDvd() {
        members.save(new Member("S1", "Ayşe", MemberType.STUDENT));
        items.save(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false));
    }

    @Test
    void borrowingDvdUsesSevenDayPeriodAndUpdatesCatalog() {
        var loan = service.borrow("D1", "S1", start);

        assertEquals(start.plusDays(7), loan.dueOn());
        assertEquals(ItemStatus.BORROWED, items.findById("D1").orElseThrow().status());
        assertEquals(1, loans.countActiveByMemberId("S1"));
    }

    @Test
    void returnClosesTheSameLoanAndMakesTheItemAvailable() {
        service.borrow("D1", "S1", start);
        String loanId = loans.findActiveLoanId("D1", "S1").orElseThrow();
        var returned = service.returnItem("D1", "S1", start.plusDays(2));

        assertEquals(returned, loans.findById(loanId).orElseThrow());
        assertFalse(returned.isActive());
        assertEquals(0, loans.countActiveByMemberId("S1"));
        assertEquals(ItemStatus.AVAILABLE, items.findById("D1").orElseThrow().status());
    }

    @Test
    void refusesFourthActiveLoanForStudent() {
        for (int index = 1; index <= 4; index++) {
            items.save(new Dvd("D" + index, "DVD " + index, ItemStatus.AVAILABLE, false));
        }
        for (int index = 1; index <= 3; index++) {
            service.borrow("D" + index, "S1", start);
        }

        assertThrows(BorrowLimitExceededException.class, () -> service.borrow("D4", "S1", start));
        assertEquals(3, loans.countActiveByMemberId("S1"));
        assertEquals(ItemStatus.AVAILABLE, items.findById("D4").orElseThrow().status());
    }

    @Test
    void refusesReferenceOnlyItems() {
        items.save(new Dvd("D2", "Archive", ItemStatus.AVAILABLE, true));

        assertThrows(ItemNotAvailableException.class, () -> service.borrow("D2", "S1", start));
    }

    @Test
    void refusesItemsAlreadyOnLoan() {
        service.borrow("D1", "S1", start);

        assertThrows(ItemNotAvailableException.class, () -> service.borrow("D1", "S1", start));
    }

    @Test
    void refusesBorrowingForUnknownMember() {
        assertThrows(MemberNotFoundException.class, () -> service.borrow("D1", "missing", start));
    }

    @Test
    void refusesBorrowingUnknownItem() {
        assertThrows(ItemNotFoundException.class, () -> service.borrow("missing", "S1", start));
    }

    @Test
    void refusesReturnWithoutMatchingActiveLoan() {
        service.borrow("D1", "S1", start);

        assertThrows(BorrowRecordNotFoundException.class, () -> service.returnItem("D1", "S2", start));
        assertEquals(1, loans.countActiveByMemberId("S1"));
    }
}
