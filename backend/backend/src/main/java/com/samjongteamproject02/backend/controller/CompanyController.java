package com.samjongteamproject02.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.company.request.CompanyMyDataRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySigninRequest;
import com.samjongteamproject02.backend.dto.company.request.CompanySignupRequest;
import com.samjongteamproject02.backend.dto.company.response.CompanyResponse;
import com.samjongteamproject02.backend.service.CompanyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
/**
 * 회사 가입/로그인/관리(일반) 컨트롤러
 * - 모회사/자회사 가입
 * - 자회사 가입요청 시 헤더 X-Company-Key 로 본사 인증
 */
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /** 모회사 가입 (COMPANY_TIER=모회사) */
    @PostMapping("/signup/hq")
    public ResponseEntity<CommonResponse<CompanyResponse>> signupHq(
            @Valid @RequestBody CompanySignupRequest request) {
        // request.companyTier 가 'COMPANY_TIER/101' 의 cd_id 를 가리키도록 프런트에서 넣어온다고 가정
        CompanyResponse result = companyService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "모회사 가입 성공", result));
    }

    /**
     * 자회사 가입 요청 (승인 대기)
     * 헤더: X-Company-Key = 모회사 본사키(aprv_cd)
     */
    @PostMapping("/signup/child")
    public ResponseEntity<CommonResponse<CompanyResponse>> signupChild(
            @RequestHeader("X-Company-Key") String hqKey,
            @Valid @RequestBody CompanySignupRequest request) {

        CompanyResponse result = companyService.requestAffiliateSignup(request, hqKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "자회사 가입요청(승인대기)", result));
    }

    /** (옵션) 통합 회원가입 엔드포인트: 필요시 유지 */
    @PostMapping("/signup")
    public ResponseEntity<CommonResponse<CompanyResponse>> signup(
            @Valid @RequestBody CompanySignupRequest request) {
        CompanyResponse result = companyService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "회원가입 성공", result));
    }

    /** 로그인 (승인완료 상태만 성공) */
    @PostMapping("/signin")
    public ResponseEntity<CommonResponse<TokenResponse>> signin(
            @Valid @RequestBody CompanySigninRequest request) {

        TokenResponse token = companyService.signin(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "로그인 성공", token));
    }

    /** 회사 정보 수정 */
    @PutMapping("/{companyId}")
    public ResponseEntity<CommonResponse<CompanyResponse>> update(
            @PathVariable("companyId") Integer companyId,
            @Valid @RequestBody CompanyMyDataRequest request) {

        CompanyResponse result = companyService.update(companyId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "회사 정보 수정 성공", result));
    }

    /** 회사 삭제 */
    @DeleteMapping("/{companyId}")
    public ResponseEntity<CommonResponse<Void>> delete(@PathVariable("companyId") Integer companyId) {
        companyService.delete(companyId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "회사 삭제 성공"));
    }

     /** 전체 회사 조회 (필터링된 가시 목록) */
    @GetMapping
    public ResponseEntity<CommonResponse<List<CompanyResponse>>> list() {
        List<CompanyResponse> result = companyService.listVisibleCompanies();
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "회사 조회 성공", result)
        );
    }

    /** 내 회사 단건 조회 */
    @GetMapping("/me")
    public ResponseEntity<CommonResponse<CompanyResponse>> getMe() {
        CompanyResponse me = companyService.getMyCompany();
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "내 회사 조회 성공", me)
        );
    }
}
