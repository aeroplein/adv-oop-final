package com.library.repository.memory;

import com.library.model.BorrowRecord;
import com.library.repository.BorrowRecordRepository;
import com.library.validation.LibraryInput;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBorrowRecordRepository implements BorrowRecordRepository {
    private final Map<String, BorrowRecord> records = new LinkedHashMap<>();

    @Override
    public void save(String loanId, BorrowRecord record) {
        records.put(LibraryInput.requireText(loanId, "loan ID").strip(), LibraryInput.requirePresent(record, "Loan record"));
    }

    @Override
    public Optional<BorrowRecord> findById(String loanId) {
        return Optional.ofNullable(records.get(LibraryInput.requireText(loanId, "loan ID").strip()));
    }

    @Override
    public Optional<String> findActiveLoanId(String itemId, String memberId) {
        String validItemId = LibraryInput.requireText(itemId, "item ID").strip();
        String validMemberId = LibraryInput.requireText(memberId, "member ID").strip();
        return records.entrySet().stream()
                .filter(entry -> {
                    BorrowRecord record = entry.getValue();
                    return record.isActive()
                            && record.itemId().equals(validItemId)
                            && record.memberId().equals(validMemberId);
                })
                .map(Map.Entry::getKey)
                .findFirst();
    }

    @Override
    public long countActiveByMemberId(String memberId) {
        String validMemberId = LibraryInput.requireText(memberId, "member ID").strip();
        return records.values().stream()
                .filter(record -> record.memberId().equals(validMemberId) && record.isActive())
                .count();
    }
}
