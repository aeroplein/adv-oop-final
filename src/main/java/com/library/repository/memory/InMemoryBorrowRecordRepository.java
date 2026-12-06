package com.library.repository.memory;

import com.library.model.BorrowRecord;
import com.library.repository.BorrowRecordRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryBorrowRecordRepository implements BorrowRecordRepository {
    private final Map<String, BorrowRecord> records = new LinkedHashMap<>();

    @Override
    public void save(String loanId, BorrowRecord record) {
        records.put(Objects.requireNonNull(loanId, "loanId"), Objects.requireNonNull(record, "record"));
    }

    @Override
    public Optional<BorrowRecord> findById(String loanId) {
        return Optional.ofNullable(records.get(loanId));
    }

    @Override
    public Optional<String> findActiveLoanId(String itemId, String memberId) {
        return records.entrySet().stream()
                .filter(entry -> {
                    BorrowRecord record = entry.getValue();
                    return record.isActive()
                            && record.itemId().equals(itemId)
                            && record.memberId().equals(memberId);
                })
                .map(Map.Entry::getKey)
                .findFirst();
    }

    @Override
    public long countActiveByMemberId(String memberId) {
        Objects.requireNonNull(memberId, "memberId");
        return records.values().stream()
                .filter(record -> record.memberId().equals(memberId) && record.isActive())
                .count();
    }
}
