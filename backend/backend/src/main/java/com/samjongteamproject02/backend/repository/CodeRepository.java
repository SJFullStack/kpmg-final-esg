package com.samjongteamproject02.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;

@Repository
public interface CodeRepository extends JpaRepository<Code, Integer> {

    // 그룹 전체 조회
    List<Code> findByGroup(CodeGroup group);

    // 그룹 + 코드 조회
    Optional<Code> findByGroupAndCode(CodeGroup group, int code);

    // 그룹 + 이름 조회
    Optional<Code> findByGroupAndName(CodeGroup group, String name);
}
