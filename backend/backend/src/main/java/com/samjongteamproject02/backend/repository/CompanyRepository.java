package com.samjongteamproject02.backend.repository;

import com.samjongteamproject02.backend.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {
    
    // 이메일로 회사 조회
    Optional<Company> findByEmail(String email);
    
    // 본사 승인키(aprv_cd)로 본사 조회
    Optional<Company> findByAprvCd(String aprvCd);
    
    boolean existsByAprvCd(String aprvCd);

    // 회사 고유코드(company_code)로 회사 조회
    Optional<Company> findByCompanyCode(String companyCode);

    // 이메일 존재 여부 확인
    boolean existsByEmail(String email);

    // 회사 고유코드 존재 여부 확인
    boolean existsByCompanyCode(String companyCode);

    // 특정 모회사(parentId) 하위 자회사 중 stateCdId(승인 상태)가 일치하는 회사들 조회
    List<Company> findAllByParentIdAndStateCdId(Integer parentId, Integer stateCdId);
    
    // 자회사(직속)만, 가입일 내림차순
    List<Company> findAllByParentIdOrderByCreatedAtDesc(Integer parentId);
}
