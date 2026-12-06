package com.library.model;

import com.library.exception.FineCalculationException;
import com.library.validation.LibraryInput;

import java.math.BigDecimal;

public record Fine(String loanId, String memberId, BigDecimal amount, boolean paid) {
    public Fine {
        LibraryInput.requireText(loanId, "loan ID");
        LibraryInput.requireText(memberId, "member ID");
        if (amount == null || amount.signum() <= 0) {
            throw new FineCalculationException("A recorded fine must have a positive amount");
        }
    }
}
