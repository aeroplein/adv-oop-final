package com.library.service;

import com.library.exception.*;
import com.library.factory.*;
import com.library.model.*;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.MemberType;
import com.library.observer.*;
import com.library.repository.memory.*;
import com.library.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    }

    @Test
    void rejectsAnItemWithoutAValidId() {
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
    void createsAnUnpaidFineForALateStudentReturn() {
        Fine fine = returnStudentDvdLate();
        assertEquals(new BigDecimal("5.00"), fine.amount());
        assertEquals("S1", fine.memberId());
        assertFalse(fine.paid());
    }

    @Test
    void acceptsFullPaymentEvenWithADifferentDecimalScale() {
        Fine fine = returnStudentDvdLate();
        assertTrue(library.payFine(fine.loanId(), new BigDecimal("5")).paid());
    }

    @Test
    void refusesPaymentForAnAlreadyPaidFine() {
        Fine fine = returnStudentDvdLate();
        library.payFine(fine.loanId(), fine.amount());
        assertThrows(FinePaymentException.class, () -> library.payFine(fine.loanId(), fine.amount()));
    }

    @Test
    void appliesTheFacultyRateWhenReturningThroughTheLibrary() {
        library.registerMember(new Member("F1", "Deniz", MemberType.FACULTY));
        library.addItem(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false));
        library.borrow("D1", "F1", start);

        Fine fine = library.returnItem("D1", "F1", start.plusDays(9)).orElseThrow();

        assertEquals(new BigDecimal("2.00"), fine.amount());
    }

    @Test
    void rejectsWrongPaymentAmountAndStillAllowsFullPayment() {
        Fine fine = returnStudentDvdLate();
        assertThrows(FinePaymentException.class, () -> library.payFine(fine.loanId(), BigDecimal.ONE));
        assertTrue(library.payFine(fine.loanId(), fine.amount()).paid());
    }

    private Fine returnStudentDvdLate() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        return library.returnItem("D1", "S1", start.plusDays(9)).orElseThrow();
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
        assertThrows(InvalidLoanDateException.class, () -> library.returnItem("D1", "S1", start.minusDays(1)));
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

    @Test
    void rejectsBorrowingWithoutADateBeforeChangingState() {
        registerStudentAndDvd();
        assertThrows(InvalidLoanDateException.class, () -> library.borrow("D1", "S1", null));
        assertEquals(0, loans.countActiveByMemberId("S1"));
        assertEquals(ItemStatus.AVAILABLE, items.findById("D1").orElseThrow().status());
    }

    @Test
    void rejectsBorrowingWhenTheDueDateWouldOverflow() {
        registerStudentAndDvd();
        assertThrows(InvalidLoanDateException.class,
                () -> library.borrow("D1", "S1", LocalDate.MAX));
    }

    @Test
    void rejectsReturningWithoutADateAndLeavesTheLoanOpen() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        assertThrows(InvalidLoanDateException.class, () -> library.returnItem("D1", "S1", null));
        assertEquals(1, loans.countActiveByMemberId("S1"));
    }

    @Test
    void reportsAnUnknownItemWhenReturning() {
        registerStudentAndDvd();
        assertThrows(ItemNotFoundException.class, () -> library.returnItem("missing", "S1", start));
    }

    @Test
    void leavesLoanOpenWhenFineCalculationFails() {
        var invalidFineService = new FineService(days -> BigDecimal.valueOf(-1),
                new FacultyMemberFineStrategy(BigDecimal.ONE));
        var libraryWithInvalidPolicy = new LibraryService(items, members, loans, invalidFineService);
        registerStudentAndDvd();
        libraryWithInvalidPolicy.borrow("D1", "S1", start);

        assertThrows(FineCalculationException.class,
                () -> libraryWithInvalidPolicy.returnItem("D1", "S1", start.plusDays(9)));
        assertEquals(1, loans.countActiveByMemberId("S1"));
        assertEquals(ItemStatus.BORROWED, items.findById("D1").orElseThrow().status());
    }

    @Test
    void rejectsNewItemsThatAreNotAvailable() {
        var dvd = new Dvd("D1", "Planet Earth", ItemStatus.BORROWED, false);

        assertThrows(RegistrationException.class, () -> library.addItem(dvd));
        assertTrue(items.findById("D1").isEmpty());
    }

    @Test
    void rejectsAMissingItemDuringRegistration() {
        assertThrows(RegistrationException.class, () -> library.addItem(null));
    }

    @Test
    void rejectsAMissingMemberDuringRegistration() {
        assertThrows(RegistrationException.class, () -> library.registerMember(null));
    }

    @Test
    void rejectsPaymentWithoutAnAmount() {
        Fine fine = returnStudentDvdLate();

        assertThrows(FinePaymentException.class, () -> library.payFine(fine.loanId(), null));
    }

    @Test
    void returningAnItemFreesASlotUnderTheBorrowingLimit() {
        library.registerMember(new Member("S1", "Ayşe", MemberType.STUDENT));
        for (int index = 1; index <= 4; index++) {
            library.addItem(new Dvd("D" + index, "Film " + index, ItemStatus.AVAILABLE, false));
        }
        library.borrow("D1", "S1", start);
        library.borrow("D2", "S1", start);
        library.borrow("D3", "S1", start);

        library.returnItem("D1", "S1", start.plusDays(1));

        assertTrue(library.borrow("D4", "S1", start.plusDays(1)).isActive());
    }

    @Test
    void addsCatalogItemsThroughConcreteFactories() {
        LibraryItem created = library.addItem(
                new BookFactory(),
                LibraryItemRequest.forBook("B1", "Effective Java", "Joshua Bloch", false));

        assertEquals(created, items.findById("B1").orElseThrow());
    }

    @Test
    void rejectsFactoryRegistrationWhenFactoryIsNull() {
        var request = LibraryItemRequest.forMedia("D1", "Planet Earth", false);

        assertThrows(InvalidLibraryInputException.class, () -> library.addItem(null, request));
    }

    @Test
    void rejectsDuplicateFactoryCreatedItemWithoutReplacingOriginal() {
        library.addItem(new DvdFactory(), LibraryItemRequest.forMedia("D1", "Planet Earth", false));

        assertThrows(RegistrationException.class, () -> library.addItem(
                new MagazineFactory(),
                LibraryItemRequest.forMedia("D1", "Science Weekly", false)));
        assertInstanceOf(Dvd.class, items.findById("D1").orElseThrow());
    }

    @Test
    void notifiesRegisteredObserverAcrossBorrowLateReturnAndPayment() {
        var observer = new InMemoryLibraryObserver();
        library.addObserver(observer);
        Fine fine = returnStudentDvdLate();
        library.payFine(fine.loanId(), fine.amount());

        List<LibraryEventType> types = observer.events().stream().map(LibraryEvent::type).toList();
        assertEquals(List.of(
                LibraryEventType.ITEM_BORROWED,
                LibraryEventType.ITEM_RETURNED,
                LibraryEventType.FINE_ISSUED,
                LibraryEventType.FINE_PAID), types);
    }

    @Test
    void removedObserverReceivesNoSubsequentEvents() {
        var observer = new InMemoryLibraryObserver();
        library.addObserver(observer);
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);

        library.removeObserver(observer);
        library.returnItem("D1", "S1", start.plusDays(2));

        assertEquals(1, observer.events().size());
        assertEquals(LibraryEventType.ITEM_BORROWED, observer.events().getFirst().type());
    }

    @Test
    void doesNotNotifyObserverWhenOperationFails() {
        var observer = new InMemoryLibraryObserver();
        library.addObserver(observer);
        registerStudentAndDvd();

        assertThrows(InvalidLoanDateException.class, () -> library.borrow("D1", "S1", null));
        assertTrue(observer.events().isEmpty());
    }

    @Test
    void rejectsNullObserverRegistration() {
        assertThrows(InvalidLibraryInputException.class, () -> library.addObserver(null));
    }

    @Test
    void rejectsDuplicateObserverRegistration() {
        var observer = new InMemoryLibraryObserver();
        library.addObserver(observer);

        assertThrows(RegistrationException.class, () -> library.addObserver(observer));
    }

    @Test
    void rejectsRemovingNullObserver() {
        assertThrows(InvalidLibraryInputException.class, () -> library.removeObserver(null));
    }

    @Test
    void rejectsRemovingUnregisteredObserver() {
        assertThrows(InvalidLibraryInputException.class, () -> library.removeObserver(new InMemoryLibraryObserver()));
    }

    @Test
    void returnNotificationSeesTheFineAlreadyRecorded() {
        registerStudentAndDvd();
        library.borrow("D1", "S1", start);
        String loanId = loans.findActiveLoanId("D1", "S1").orElseThrow();
        List<String> paymentErrors = new ArrayList<>();
        library.addObserver(event -> {
            if (event.type() == LibraryEventType.ITEM_RETURNED) {
                FinePaymentException error = assertThrows(FinePaymentException.class,
                        () -> library.payFine(loanId, BigDecimal.ONE));
                paymentErrors.add(error.getMessage());
            }
        });

        assertEquals(loanId, library.returnItem("D1", "S1", start.plusDays(9)).orElseThrow().loanId());
        assertEquals(List.of("Payment must match the full fine amount: 5.00"), paymentErrors);
    }

    @Test
    void failingReturnObserverDoesNotPreventFineOrLaterNotifications() {
        var receiver = new InMemoryLibraryObserver();
        library.addObserver(event -> {
            if (event.type() == LibraryEventType.ITEM_RETURNED) {
                throw new IllegalStateException("Test observer rejected the return notification");
            }
        });
        library.addObserver(receiver);

        Fine fine = returnStudentDvdLate();

        assertEquals(ItemStatus.AVAILABLE, items.findById("D1").orElseThrow().status());
        assertFalse(loans.findById(fine.loanId()).orElseThrow().isActive());
        assertEquals(List.of(LibraryEventType.ITEM_BORROWED, LibraryEventType.ITEM_RETURNED,
                LibraryEventType.FINE_ISSUED), receiver.events().stream().map(LibraryEvent::type).toList());
        assertTrue(library.payFine(fine.loanId(), fine.amount()).paid());
    }

    @Test
    void paddedIdentifiersResolveToTheSameRecordsAndNotifications() {
        var observer = new InMemoryLibraryObserver();
        library.addObserver(observer);
        library.registerMember(new Member(" S1 ", "Ayşe", MemberType.STUDENT));
        library.addItem(new Dvd(" D1 ", "Planet Earth", ItemStatus.AVAILABLE, false));

        BorrowRecord loan = library.borrow("D1", " S1 ", start);
        LibraryEvent borrowed = observer.events().getFirst();

        assertEquals(loan.itemId(), items.findById(borrowed.targetId()).orElseThrow().id());
        assertEquals(loan.memberId(), members.findById(borrowed.memberId()).orElseThrow().id());
        assertEquals(1, loans.countActiveByMemberId(" S1 "));
        assertEquals(List.of(borrowed), observer.eventsForMember(" S1 "));
        Fine fine = library.returnItem(" D1 ", "S1", start.plusDays(9)).orElseThrow();
        assertEquals("S1", fine.memberId());
        assertTrue(library.payFine(" " + fine.loanId() + " ", fine.amount()).paid());
    }

    @Test
    void treatsFactoryAndDirectItemIdsAsTheSameCatalogKey() {
        library.addItem(new Dvd(" D1 ", "Original", ItemStatus.AVAILABLE, false));

        assertThrows(RegistrationException.class, () -> library.addItem(
                new DvdFactory(), LibraryItemRequest.forMedia("D1", "Duplicate", false)));
        assertEquals("Original", items.findById(" D1 ").orElseThrow().title());
    }
}
