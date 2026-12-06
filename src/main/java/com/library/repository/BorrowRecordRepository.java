package com.library.repository;

import com.library.model.BorrowRecord;
import java.util.Optional;

public interface BorrowRecordRepository {
    void save(String loanId, BorrowRecord record);
    Optional<BorrowRecord> findById(String loanId);
    Optional<String> findActiveLoanId(String itemId, String memberId);
    long countActiveByMemberId(String memberId);
}
