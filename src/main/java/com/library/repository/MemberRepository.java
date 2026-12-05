package com.library.repository;

import com.library.model.Member;

import java.util.Optional;

public interface MemberRepository {
    Optional<Member> findById(String id);

    void save(Member member);
}
