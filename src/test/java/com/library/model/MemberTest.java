package com.library.model;

import com.library.exception.InvalidLibraryInputException;
import com.library.model.enums.MemberType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberTest {
    @Test
    void studentsShareTheStudentBorrowLimit() {
        Member first = new Member("S1", "Ayşe", MemberType.STUDENT);
        Member second = new Member("S2", "Deniz", MemberType.STUDENT);

        assertEquals(3, first.getBorrowLimit());
        assertEquals(first.getBorrowLimit(), second.getBorrowLimit());
    }

    @Test
    void facultyMemberUsesTheFacultyBorrowLimit() {
        Member member = new Member("F1", "Ece", MemberType.FACULTY);

        assertEquals(5, member.getBorrowLimit());
    }

    @Test
    void memberRequiresATypeToDetermineTheBorrowLimit() {
        assertThrows(InvalidLibraryInputException.class, () -> new Member("M1", "Can", null));
    }
}
