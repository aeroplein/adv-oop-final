package com.library.repository.memory;

import com.library.model.Member;
import com.library.repository.MemberRepository;
import com.library.validation.LibraryInput;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryMemberRepository implements MemberRepository {
    private final Map<String, Member> members = new HashMap<>();

    @Override
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(members.get(LibraryInput.requireText(id, "member ID").strip()));
    }

    @Override
    public void save(Member member) {
        LibraryInput.requirePresent(member, "Member");
        members.put(LibraryInput.requireText(member.id(), "member ID").strip(), member);
    }
}
