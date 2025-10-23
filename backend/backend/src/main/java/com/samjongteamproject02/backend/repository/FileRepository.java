package com.samjongteamproject02.backend.repository;

import com.samjongteamproject02.backend.domain.File;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends JpaRepository<File, Long> {

    // 회사 ID 기준으로 해당 회사의 모든 파일 조회
    List<File> findByCompany_Id(Integer companyId);

    // 회사 ID + 파일명으로 조회 (중복 방지 체크용)
    Optional<File> findByCompany_IdAndName(Integer companyId, String name);

    // 단건 조회 (회사 소유권 확인 포함)
    Optional<File> findByIdAndCompany_Id(Integer companyId, Long fileId);

    // 중복 체크
    boolean existsByCompany_IdAndChecksum(Integer companyId, String checksum); // ⬅️ 리턴타입 boolean 권장
}
