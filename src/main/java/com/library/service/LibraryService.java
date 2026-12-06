package com.library.service;

import com.library.exception.BorrowRecordNotFoundException;
import com.library.exception.FinePaymentException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.RegistrationException;
import com.library.model.BorrowRecord;
import com.library.model.Fine;
import com.library.model.LibraryItem;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ItemRepository;
import com.library.repository.MemberRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class LibraryService {
    private final ItemRepository items;
    private final MemberRepository members;
    private final BorrowRecordRepository loans;
    private final BorrowingService borrowing;
    private final FineService fineService;
    private final Map<String, Fine> fines = new HashMap<>();

    public LibraryService(ItemRepository items, MemberRepository members,
                          BorrowRecordRepository loans, FineService fineService) {
        this.borrowing = new BorrowingService(items, members, loans);
        this.items = items;
        this.members = members;
        this.loans = loans;
        this.fineService = Objects.requireNonNull(fineService, "fineService");
    }

    public void addItem(LibraryItem item) {
        if (item == null || item.id().isBlank() || item.status() != ItemStatus.AVAILABLE) {
            throw new RegistrationException("A new item must have an ID and be available");
        }
        if (items.findById(item.id()).isPresent()) {
            throw new RegistrationException("Item already registered: " + item.id());
        }
        items.save(item);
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

    public BorrowRecord borrow(String itemId, String memberId, LocalDate borrowedOn) {
        return borrowing.borrow(itemId, memberId, borrowedOn);
    }

    public Optional<Fine> returnItem(String itemId, String memberId, LocalDate returnedOn) {
        String loanId = loans.findActiveLoanId(itemId, memberId)
                .orElseThrow(() -> new BorrowRecordNotFoundException(itemId, memberId));
        BorrowRecord returned = loans.findById(loanId)
                .orElseThrow(() -> new BorrowRecordNotFoundException(itemId, memberId))
                .withReturnDate(returnedOn);
        Member member = members.findById(memberId).orElseThrow(() -> new MemberNotFoundException(memberId));
        BigDecimal amount = fineService.calculate(returned, member);

        borrowing.returnItem(itemId, memberId, returnedOn);
        if (amount.signum() <= 0) {
            return Optional.empty();
        }
        Fine fine = new Fine(loanId, memberId, amount, false);
        fines.put(loanId, fine);
        return Optional.of(fine);
    }

    public Fine payFine(String loanId, BigDecimal amount) {
        Fine fine = fines.get(loanId);
        if (fine == null) {
            throw new FinePaymentException("No fine exists for loan: " + loanId);
        }
        if (fine.paid()) {
            throw new FinePaymentException("Fine has already been paid: " + loanId);
        }
        if (amount == null || fine.amount().compareTo(amount) != 0) {
            throw new FinePaymentException("Payment must match the full fine amount: " + fine.amount());
        }
        Fine paid = new Fine(loanId, fine.memberId(), fine.amount(), true);
        fines.put(loanId, paid);
        return paid;
    }
}
