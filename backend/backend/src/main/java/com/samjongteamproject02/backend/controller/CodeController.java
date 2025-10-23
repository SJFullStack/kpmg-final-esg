package com.samjongteamproject02.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.dto.common.response.CodeResponse;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.service.CodeService;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/code")
@SecurityRequirements(value = {}) // ✅ 이 컨트롤러의 모든 엔드포인트 보안 요구 제거
public class CodeController {

    private final CodeService codeService;

    /** 특정 그룹 전체 코드 조회
     * 예) GET /api/code/group/METRIC
     */
    @GetMapping("/group/{group}")
    public ResponseEntity<CommonResponse<List<CodeResponse>>> getCodesByGroup(
            @PathVariable("group") String group) {

        CodeGroup enumGroup = parseGroupOrBadRequest(group);
        return ResponseEntity.ok(
                CommonResponse.success(200, "조회 성공",
                        codeService.getCodesByGroup(enumGroup))
        );
    }

    /** cd_id(코드 PK: Integer) 기준 단일 코드 조회
     * 예) GET /api/code/id/10
     */
    @GetMapping("/id/{id}")
    public ResponseEntity<CommonResponse<CodeResponse>> getCodeById(
            @PathVariable("id") Integer id) {
        return ResponseEntity.ok(
                CommonResponse.success(200, "조회 성공",
                        codeService.getCodeById(id))
        );
    }

    /** 그룹 + 코드번호 기준 단일 코드 조회
     * 예) GET /api/code/STATUS/401
     */
    @GetMapping("/{group}/{code}")
    public ResponseEntity<CommonResponse<CodeResponse>> getCodeByGroupAndCode(
            @PathVariable String group,
            @PathVariable int code) {

        CodeGroup enumGroup = parseGroupOrBadRequest(group);
        return ResponseEntity.ok(
                CommonResponse.success(200, "조회 성공",
                        codeService.getCodeByGroupAndCode(enumGroup, code))
        );
    }

    // ----------------- helpers -----------------
    /** PathVariable 문자열을 CodeGroup(Enum)으로 변환 (대소문자 무시).
     *  유효하지 않으면 400 반환.
     */
    private CodeGroup parseGroupOrBadRequest(String group) {
        try {
            return CodeGroup.valueOf(group.trim().toUpperCase());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "유효하지 않은 코드 그룹입니다. 허용값: COMPANY_TIER, DATA_TYPE, METRIC, STATUS, INDUSTRY"
            );
        }
    }
}
