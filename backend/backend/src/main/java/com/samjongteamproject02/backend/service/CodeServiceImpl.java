package com.samjongteamproject02.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // ✅ 추가
import lombok.RequiredArgsConstructor;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.dto.common.response.CodeResponse;
import com.samjongteamproject02.backend.repository.CodeRepository;

@Service
@RequiredArgsConstructor
public class CodeServiceImpl implements CodeService {

    private final CodeRepository codeRepository;

    /** 그룹(enum)으로 코드 전체 목록 조회 */
    @Override
    @Transactional(readOnly = true)
    public List<CodeResponse> getCodesByGroup(Code.CodeGroup group) {
        return codeRepository.findByGroup(group)
                .stream().map(this::toResponse).toList();
    }

    /** 코드 ID로 단일 코드 조회 (PK가 Integer) */
    @Override
    @Transactional(readOnly = true)
    public CodeResponse getCodeById(Integer id) { // ✅ Long → Integer
        Code code = codeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Code not found: " + id));
        return toResponse(code);
    }

    /** 전체 코드 조회 */
    @Override
    @Transactional(readOnly = true)
    public List<CodeResponse> getAllCodes() {
        return codeRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CodeResponse getCodeByGroupAndCode(CodeGroup group, int cdCode) {
        
        // ✅ enum 이므로 문자열 정규화 불필요. 널만 방어.
        if (group == null) {
            throw new IllegalArgumentException("Invalid code group: null");
        }
        final Code.CodeGroup codeGroup = group;

        // 2) 레포지토리 조회
        Code entity = codeRepository.findByGroupAndCode(codeGroup, cdCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Code not found: group=" + codeGroup + ", code=" + cdCode
                ));

        // 3) 응답 변환
        return toResponse(entity);
}


    // --- 공용 변환기 ---
    private CodeResponse toResponse(Code code) {
        return CodeResponse.builder()
                .cdId(code.getId())           // Integer
                .cdGroup(code.getGroup())     // CodeGroup (Enum)
                .cdCode(code.getCode())       // ✅ getCdCode() 아님, getCode()
                .cdName(code.getName())
                .build();
    }
}
