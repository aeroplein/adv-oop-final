package com.library.repository;

import com.library.model.Member;
import com.library.model.enums.MemberType;
import com.library.repository.memory.InMemoryMemberRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryMemberRepositoryTest {
    @Test
    void savesAndFindsMemberById() {
        var repository = new InMemoryMemberRepository();
        var member = new Member("S1", "Ayşe", MemberType.STUDENT);

        repository.save(member);

        assertEquals(member, repository.findById("S1").orElseThrow());
    }

    @Test
    void unknownMemberProducesEmptyOptional() {
        var repository = new InMemoryMemberRepository();

        assertTrue(repository.findById("missing").isEmpty());
    }
}
