package com.library.service;

import com.library.exception.*;
import com.library.model.*;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.MemberType;
import com.library.repository.memory.*;
import com.library.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {
    private final InMemoryItemRepository items = new InMemoryItemRepository();
    private final InMemoryMemberRepository members = new InMemoryMemberRepository();
    private final InMemoryBorrowRecordRepository loans = new InMemoryBorrowRecordRepository();
    private final LibraryService library = new LibraryService(items, members, loans,
            new FineService(new StudentMemberFineStrategy(new BigDecimal("2.50")),
                    new FacultyMemberFineStrategy(new BigDecimal("1.00"))));
    private final LocalDate start = LocalDate.of(2026, 12, 1);

    private void registerStudentAndDvd() {
        library.registerMember(new Member("S1", "Ayşe", MemberType.STUDENT));
        library.addItem(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false));
    }

    @Test
    void rejectsRegistrationWithoutAValidId() {
        assertThrows(RegistrationException.class,
                () -> library.registerMember(new Member(" ", "Ayşe", MemberType.STUDENT)));
        assertThrows(RegistrationException.class,
                () -> library.addItem(new Dvd("", "Film", ItemStatus.AVAILABLE, false)));
    }

    @Test
    void refusesASecondReturnForTheSameLoan() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        library.returnItem("D1", "S1", start.plusDays(1));
        assertThrows(BorrowRecordNotFoundException.class,
                () -> library.returnItem("D1", "S1", start.plusDays(2)));
    }

    @Test
    void rejectsDuplicateMaterialWithoutReplacingTheOriginal() {
        registerStudentAndDvd();
        assertThrows(RegistrationException.class,
                () -> library.addItem(new Magazine("D1", "Science", ItemStatus.AVAILABLE, false)));
        assertInstanceOf(Dvd.class, items.findById("D1").orElseThrow());
    }

    @Test
    void rejectsDuplicateMemberWithoutReplacingTheOriginal() {
        registerStudentAndDvd();
        assertThrows(RegistrationException.class,
                () -> library.registerMember(new Member("S1", "Deniz", MemberType.FACULTY)));
        assertEquals(MemberType.STUDENT, members.findById("S1").orElseThrow().type());
    }

    @Test
    void chargesAndAcceptsFullPaymentForLateReturn() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        Fine fine = library.returnItem("D1", "S1", start.plusDays(9)).orElseThrow();
        assertEquals(new BigDecimal("5.00"), fine.amount());
        assertEquals("S1", fine.memberId());
        assertFalse(fine.paid());
        assertTrue(library.payFine(fine.loanId(), new BigDecimal("5")).paid());
        assertThrows(FinePaymentException.class, () -> library.payFine(fine.loanId(), fine.amount()));
    }

    @Test
    void rejectsWrongPaymentAmountAndStillAllowsFullPayment() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        Fine fine = library.returnItem("D1", "S1", start.plusDays(9)).orElseThrow();
        assertThrows(FinePaymentException.class, () -> library.payFine(fine.loanId(), BigDecimal.ONE));
        assertTrue(library.payFine(fine.loanId(), fine.amount()).paid());
    }

    @Test
    void onTimeReturnCreatesNoPayableFine() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        String loanId = loans.findActiveLoanId("D1", "S1").orElseThrow();
        assertTrue(library.returnItem("D1", "S1", start.plusDays(7)).isEmpty());
        assertThrows(FinePaymentException.class, () -> library.payFine(loanId, BigDecimal.ONE));
    }

    @Test
    void invalidReturnLeavesLoanOpenAndItemBorrowed() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        assertThrows(IllegalArgumentException.class, () -> library.returnItem("D1", "S1", start.minusDays(1)));
        assertEquals(1, loans.countActiveByMemberId("S1"));
        assertEquals(ItemStatus.BORROWED, items.findById("D1").orElseThrow().status());
    }

    @Test
    void borrowingAgainKeepsTheEarlierReturnedRecord() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        String first = loans.findActiveLoanId("D1", "S1").orElseThrow();
        library.returnItem("D1", "S1", start.plusDays(1));
        library.borrow("D1", "S1", start.plusDays(2));
        assertNotEquals(first, loans.findActiveLoanId("D1", "S1").orElseThrow());
        assertFalse(loans.findById(first).orElseThrow().isActive());
    }

    @Test
    void appliesEachMaterialPeriodThroughTheBorrowOperation() {
        registerStudentAndDvd();
        library.addItem(new Book("B1", "Java", "Author", ItemStatus.AVAILABLE, false));
        library.addItem(new Magazine("M1", "Science", ItemStatus.AVAILABLE, false));
        assertEquals(start.plusDays(14), library.borrow("B1", "S1", start).dueOn());
        assertEquals(start.plusDays(7), library.borrow("D1", "S1", start).dueOn());
        assertEquals(start.plusDays(3), library.borrow("M1", "S1", start).dueOn());
    }

    @Test
    void facultyCanBorrowFiveItemsButNotSix() {
        library.registerMember(new Member("F1", "Deniz", MemberType.FACULTY));
        for (int index = 1; index <= 6; index++) {
            library.addItem(new Dvd("D" + index, "Film " + index, ItemStatus.AVAILABLE, false));
        }
        for (int index = 1; index <= 5; index++) {
            library.borrow("D" + index, "F1", start);
        }
        assertThrows(BorrowLimitExceededException.class, () -> library.borrow("D6", "F1", start));
        assertEquals(5, loans.countActiveByMemberId("F1"));
    }
}
