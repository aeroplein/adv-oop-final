package com.library.service;

import com.library.exception.FinePaymentException;
import com.library.exception.InvalidLibraryInputException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.RegistrationException;
import com.library.factory.LibraryItemFactory;
import com.library.factory.LibraryItemRequest;
import com.library.model.BorrowRecord;
import com.library.model.Fine;
import com.library.model.LibraryItem;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.observer.LibraryEvent;
import com.library.observer.LibraryEventType;
import com.library.observer.LibraryObserver;
import com.library.observer.LibrarySubject;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ItemRepository;
import com.library.repository.MemberRepository;
import com.library.validation.LibraryInput;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class LibraryService implements LibrarySubject {
    private final ItemRepository items;
    private final MemberRepository members;
    private final BorrowingService borrowing;
    private final FineService fineService;
    private final Map<String, Fine> fines = new HashMap<>();
    private final Set<LibraryObserver> observers = new LinkedHashSet<>();

    public LibraryService(ItemRepository items, MemberRepository members,
                          BorrowRecordRepository loans, FineService fineService) {
        this.borrowing = new BorrowingService(items, members, loans);
        this.items = items;
        this.members = members;
        this.fineService = LibraryInput.requirePresent(fineService, "fineService");
    }

    public void addItem(LibraryItem item) {
        if (item == null || item.id() == null || item.id().isBlank() || item.status() != ItemStatus.AVAILABLE) {
            throw new RegistrationException("A new item must have an ID and be available");
        }
        if (items.findById(item.id()).isPresent()) {
            throw new RegistrationException("Item already registered: " + item.id());
        }
        items.save(item);
    }

    public LibraryItem addItem(LibraryItemFactory factory, LibraryItemRequest request) {
        LibraryInput.requirePresent(factory, "factory");
        LibraryItem item = factory.createAvailable(request);
        addItem(item);
        return item;
    }

    public void registerMember(Member member) {
        if (member == null || member.id().isBlank()) {
            throw new RegistrationException("A member must have an ID");
        }
        if (members.findById(member.id()).isPresent()) {
            throw new RegistrationException("Member already registered: " + member.id());
        }
        members.save(member);
    }

    @Override
    public void addObserver(LibraryObserver observer) {
        LibraryInput.requirePresent(observer, "observer");
        if (!observers.add(observer)) {
            throw new RegistrationException("Observer already registered");
        }
    }

    @Override
    public void removeObserver(LibraryObserver observer) {
        LibraryInput.requirePresent(observer, "observer");
        if (!observers.remove(observer)) {
            throw new InvalidLibraryInputException("Observer is not registered");
        }
    }

    public BorrowRecord borrow(String itemId, String memberId, LocalDate borrowedOn) {
        BorrowRecord record = borrowing.borrow(itemId, memberId, borrowedOn);
        notifyObservers(new LibraryEvent(
                LibraryEventType.ITEM_BORROWED,
                record.itemId(),
                record.memberId(),
                "Borrowed item " + record.itemId() + " due on " + record.dueOn()));
        return record;
    }

    public Optional<Fine> returnItem(String itemId, String memberId, LocalDate returnedOn) {
        BorrowingService.PreparedReturn prepared = borrowing.prepareReturn(itemId, memberId, returnedOn);
        BorrowRecord record = prepared.record();
        Member member = members.findById(record.memberId())
                .orElseThrow(() -> new MemberNotFoundException(record.memberId()));
        BigDecimal amount = fineService.calculate(record, member);
        Optional<Fine> assessedFine = amount.signum() > 0
                ? Optional.of(new Fine(prepared.loanId(), member.id(), amount, false))
                : Optional.empty();

        borrowing.completeReturn(prepared);
        assessedFine.ifPresent(fine -> fines.put(fine.loanId(), fine));
        notifyObservers(new LibraryEvent(
                LibraryEventType.ITEM_RETURNED,
                record.itemId(),
                member.id(),
                "Returned item " + record.itemId() + " on " + returnedOn));
        assessedFine.ifPresent(fine -> notifyObservers(new LibraryEvent(
                LibraryEventType.FINE_ISSUED,
                fine.loanId(),
                fine.memberId(),
                "Issued fine of " + fine.amount() + " for loan " + fine.loanId())));
        return assessedFine;
    }

    public Fine payFine(String loanId, BigDecimal amount) {
        Fine fine = loanId == null ? null : fines.get(loanId.strip());
        if (fine == null) {
            throw new FinePaymentException("No fine exists for loan: " + loanId);
        }
        if (fine.paid()) {
            throw new FinePaymentException("Fine has already been paid: " + loanId);
        }
        if (amount == null || fine.amount().compareTo(amount) != 0) {
            throw new FinePaymentException("Payment must match the full fine amount: " + fine.amount());
        }
        Fine paid = new Fine(fine.loanId(), fine.memberId(), fine.amount(), true);
        fines.put(paid.loanId(), paid);
        notifyObservers(new LibraryEvent(
                LibraryEventType.FINE_PAID,
                paid.loanId(),
                paid.memberId(),
                "Paid fine of " + paid.amount() + " for loan " + paid.loanId()));
        return paid;
    }

    private void notifyObservers(LibraryEvent event) {
        for (LibraryObserver observer : List.copyOf(observers)) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException ignored) {
                // Notifications are best effort. The library operation has already succeeded.
            }
        }
    }
}
