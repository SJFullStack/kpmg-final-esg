package com.samjongteamproject02.backend.util;

import org.springframework.stereotype.Component;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.repository.CodeRepository;

@Component
public class CodeBook {

    private final CodeRepository codeRepository;

    public CodeBook(CodeRepository codeRepository) {
        this.codeRepository = codeRepository;
    }

    // 그룹은 Enum 사용
    public static final CodeGroup GROUP_TIER     = CodeGroup.COMPANY_TIER;
    public static final CodeGroup GROUP_STATUS   = CodeGroup.STATUS;
    public static final CodeGroup GROUP_INDUSTRY = CodeGroup.INDUSTRY;

    // 예시: 티어
    public int TIER_HQ()    { return getId(GROUP_TIER, 101); }
    public int TIER_CHILD() { return getId(GROUP_TIER, 102); }

    // 예시: 상태
    public int STATUS_PENDING()  { return getId(GROUP_STATUS, 401); }
    public int STATUS_APPROVED() { return getId(GROUP_STATUS, 402); }
    public int STATUS_REJECTED() { return getId(GROUP_STATUS, 403); }

    public int getIndustryIdByCode(int cdCode) {
        return getId(GROUP_INDUSTRY, cdCode);
    }

    public int getId(CodeGroup group, int code) {
        Code c = codeRepository.findByGroupAndCode(group, code)
            .orElseThrow(() -> new IllegalArgumentException("code not found: " + group + ":" + code));
        return c.getId(); // ✅ 이제 Integer → int 오토언박싱
    }

    // (필요하다면) 하위호환용 String → Enum 변환
    public int getId(String group, int code) {
        return getId(CodeGroup.valueOf(group), code);
    }
}
