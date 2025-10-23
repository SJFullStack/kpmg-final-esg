package com.samjongteamproject02.backend.service;

import java.util.List;

import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;
import com.samjongteamproject02.backend.dto.company.request.CompanyMyDataRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySigninRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySignupRequest;
import com.samjongteamproject02.backend.dto.company.response.CompanyResponse;

public interface CompanyService {
    // 가입
    CompanyResponse signup(CompanySignupRequest request);                           // 모회사(또는 일반) 가입
    CompanyResponse requestAffiliateSignup(CompanySignupRequest req, String hqKey); // 자회사 가입요청(승인대기)

    // 로그인
    TokenResponse signin(CompanySigninRequest request);

    // 관리자(모회사) 전용
    List<CompanyResponse> listPendingChildren(String hqKey);
    CompanyResponse approveChild(Integer childId, Integer tierCdId);
    CompanyResponse rejectChild(Integer childId);
    String rotateHqKey(String hqKey);

    // 현재 로그인 회사(토큰 기준) 단건 조회
    CompanyResponse getMyCompany();
    /**
     * 요구사항:
     * - 모회사면: 본인 + 나머지 회사들(createdAt DESC)
     * - 모회사가 아니면: 본인만
     */
    List<CompanyResponse> listVisibleCompanies();

    // 수정/삭제
    CompanyResponse update(Integer companyId, CompanyMyDataRequest request);
    void delete(Integer companyId);
}
