package com.samjongteamproject02.backend.controller;

import java.util.List;

import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.company.request.ApproveChildRequest;
import com.samjongteamproject02.backend.dto.company.response.CompanyResponse;
import com.samjongteamproject02.backend.service.CompanyService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/**
 * 관리자(모회사) 전용: 승인 전용 목록 / 승인 / 반려 / 본사키 교체
 * 인증: 헤더 X-Company-Key = 모회사 aprv_cd
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/company/admin")
public class CompanyAdminController {

    private final CompanyService companyService;

    /** 
     * 모회사 전용 – 승인 대기 목록 조회
     * 헤더: X-Company-Key = 본사 키
     */
    @GetMapping("/pending")
    public ResponseEntity<CommonResponse<List<CompanyResponse>>> listPending(
            @RequestHeader("X-Company-Key") String hqKey) {

        List<CompanyResponse> result = companyService.listPendingChildren(hqKey);
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "승인 대기 목록", result)
        );
    }

    /** 자회사 승인 */
    @PatchMapping("/approve/{childId}")
    public ResponseEntity<CommonResponse<CompanyResponse>> approve(
            @PathVariable("childId") Integer childId, 
            @RequestBody ApproveChildRequest request) {

        CompanyResponse result = companyService.approveChild(childId, request.getTierCdId());
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "승인 완료", result)
        );
    }

    /** 자회사 반려(사유는 선택) */
    @PatchMapping("/reject/{childId}")
    public ResponseEntity<CommonResponse<CompanyResponse>> reject(
            @PathVariable("childId") Integer childId) {
        CompanyResponse result = companyService.rejectChild(childId);
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "반려 완료", result)
        );
    }

    /** 본사 키(aprv_cd) 무작위(8자리) 교체 */
    @PostMapping("/hq-key/rotate")
    public ResponseEntity<CommonResponse<String>> rotateKey(
            @RequestHeader("X-Company-Key") String hqKey) {

        String newKey = companyService.rotateHqKey(hqKey); // ✅ 바디 없이 생성
        return ResponseEntity.ok(
                CommonResponse.success(HttpStatus.OK.value(), "본사 키 교체 완료", newKey)
        );
    }
}
