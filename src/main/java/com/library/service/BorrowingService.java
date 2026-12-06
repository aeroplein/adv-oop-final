package com.library.service;

import com.library.contract.Borrowable;
import com.library.exception.BorrowLimitExceededException;
import com.library.exception.BorrowRecordNotFoundException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.BorrowRecord;
import com.library.model.LibraryItem;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.ItemRepository;
import com.library.repository.MemberRepository;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class BorrowingService implements Borrowable {
    private final ItemRepository items;
    private final MemberRepository members;
    private final BorrowRecordRepository loans;

    public BorrowingService(ItemRepository items, MemberRepository members, BorrowRecordRepository loans) {
        this.items = Objects.requireNonNull(items, "items");
        this.members = Objects.requireNonNull(members, "members");
        this.loans = Objects.requireNonNull(loans, "loans");
    }

    @Override
    public BorrowRecord borrow(String itemId, String memberId, LocalDate borrowedOn) {
        Member member = members.findById(memberId).orElseThrow(() -> new MemberNotFoundException(memberId));
        LibraryItem item = findItem(itemId);
        if (item.referenceOnly() || item.status() != ItemStatus.AVAILABLE) {
            throw new ItemNotAvailableException(itemId);
        }
        if (loans.countActiveByMemberId(memberId) >= member.getBorrowLimit()) {
            throw new BorrowLimitExceededException(memberId);
        }

        LocalDate dueOn = borrowedOn.plusDays(item.type().loanPeriodDays());
        BorrowRecord record = new BorrowRecord(itemId, memberId, borrowedOn, dueOn);
        LibraryItem borrowedItem = item.withStatus(ItemStatus.BORROWED);
        loans.save(UUID.randomUUID().toString(), record);
        items.save(borrowedItem);
        return record;
    }

    @Override
    public BorrowRecord returnItem(String itemId, String memberId, LocalDate returnedOn) {
        LibraryItem item = findItem(itemId);
        String loanId = loans.findActiveLoanId(itemId, memberId)
                .orElseThrow(() -> new BorrowRecordNotFoundException(itemId, memberId));
        BorrowRecord returned = loans.findById(loanId)
                .orElseThrow(() -> new BorrowRecordNotFoundException(itemId, memberId))
                .withReturnDate(returnedOn);
        LibraryItem availableItem = item.withStatus(ItemStatus.AVAILABLE);
        loans.save(loanId, returned);
        items.save(availableItem);
        return returned;
    }

    private LibraryItem findItem(String itemId) {
        return items.findById(itemId).orElseThrow(() -> new ItemNotFoundException(itemId));
    }
}
