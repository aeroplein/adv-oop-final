package com.library.service;

import com.library.exception.FineCalculationException;
import com.library.model.BorrowRecord;
import com.library.model.Dvd;
import com.library.model.Member;
import com.library.model.enums.ItemStatus;
import com.library.model.enums.MemberType;
import com.library.repository.memory.InMemoryBorrowRecordRepository;
import com.library.repository.memory.InMemoryItemRepository;
import com.library.repository.memory.InMemoryMemberRepository;
import com.library.strategy.FacultyMemberFineStrategy;
import com.library.strategy.StudentMemberFineStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FineServiceTest {
    @Test
    void rejectsNegativeResultFromCustomFineStrategy() {
        FineService invalid = new FineService(days -> BigDecimal.valueOf(-1), days -> BigDecimal.ZERO);
        var returned = studentLoan.withReturnDate(start.plusDays(9));

        assertThrows(FineCalculationException.class, () -> invalid.calculate(returned, student));
    }

    @Test
    void rejectsNegativeStudentDailyRate() {
        assertThrows(FineCalculationException.class,
                () -> new StudentMemberFineStrategy(new BigDecimal("-1")));
    }

    @Test
    void rejectsNegativeFacultyDailyRate() {
        assertThrows(FineCalculationException.class,
                () -> new FacultyMemberFineStrategy(new BigDecimal("-1")));
    }

    private final FineService fines = new FineService(
            new StudentMemberFineStrategy(new BigDecimal("2.50")),
            new FacultyMemberFineStrategy(new BigDecimal("1.00")));
    private final LocalDate start = LocalDate.of(2026, 12, 1);
    private final Member student = new Member("S1", "Ayşe", MemberType.STUDENT);
    private final BorrowRecord studentLoan = new BorrowRecord("D1", "S1", start, start.plusDays(7));

    @Test
    void calculatesStudentFineFromTheActualReturn() {
        var items = new InMemoryItemRepository();
        var members = new InMemoryMemberRepository();
        var borrowing = new BorrowingService(items, members, new InMemoryBorrowRecordRepository());
        items.save(new Dvd("D1", "Planet Earth", ItemStatus.AVAILABLE, false));
        members.save(student);
        borrowing.borrow("D1", "S1", start);

        BorrowRecord returned = borrowing.returnItem("D1", "S1", start.plusDays(9));

        assertEquals(new BigDecimal("5.00"), fines.calculate(returned, student));
    }

    @Test
    void appliesTheFacultyRateToTheSameDelay() {
        var faculty = new Member("F1", "Deniz", MemberType.FACULTY);
        var returned = new BorrowRecord("D1", "F1", start, start.plusDays(7))
                .withReturnDate(start.plusDays(9));

        assertEquals(new BigDecimal("2.00"), fines.calculate(returned, faculty));
    }

    @Test
    void chargesNothingForAnOnTimeReturn() {
        var returned = studentLoan.withReturnDate(studentLoan.dueOn());

        assertEquals(BigDecimal.ZERO, fines.calculate(returned, student));
    }

    @Test
    void rejectsCalculationBeforeReturn() {
        assertThrows(FineCalculationException.class, () -> fines.calculate(studentLoan, student));
    }

    @Test
    void rejectsUsingAnotherMembersRateForTheLoan() {
        var other = new Member("F1", "Deniz", MemberType.FACULTY);
        var returned = studentLoan.withReturnDate(start.plusDays(9));

        assertThrows(FineCalculationException.class, () -> fines.calculate(returned, other));
    }

    @Test
    void rejectsAMissingStudentStrategy() {
        assertThrows(FineCalculationException.class, () -> new FineService(null, days -> BigDecimal.ZERO));
    }

    @Test
    void rejectsAMissingFacultyStrategy() {
        assertThrows(FineCalculationException.class, () -> new FineService(days -> BigDecimal.ZERO, null));
    }

    @Test
    void rejectsCalculationWithoutALoan() {
        assertThrows(FineCalculationException.class, () -> fines.calculate(null, student));
    }

    @Test
    void rejectsCalculationWithoutAMember() {
        assertThrows(FineCalculationException.class, () -> fines.calculate(studentLoan, null));
    }

    @Test
    void rejectsAMissingResultFromCustomFineStrategy() {
        FineService invalid = new FineService(days -> null, days -> BigDecimal.ZERO);
        var returned = studentLoan.withReturnDate(start.plusDays(9));

        assertThrows(FineCalculationException.class, () -> invalid.calculate(returned, student));
    }
}
