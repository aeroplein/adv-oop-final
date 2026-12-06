package com.library.model;

import com.library.exception.FineCalculationException;
import com.library.exception.InvalidLibraryInputException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FineTest {
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-1"})
    void rejectsAnAmountThatCannotBeRecordedAsAFine(String amount) {
        BigDecimal value = amount == null ? null : new BigDecimal(amount);
        assertThrows(FineCalculationException.class, () -> new Fine("L1", "M1", value, false));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void rejectsAFineWithoutALoanId(String loanId) {
        assertThrows(InvalidLibraryInputException.class, () -> new Fine(loanId, "M1", BigDecimal.ONE, false));
    }
}
