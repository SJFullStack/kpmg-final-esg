package com.samjongteamproject02.backend.service;

import java.util.List;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.dto.common.response.CodeResponse;

public interface CodeService {

    /** 그룹(Enum)으로 코드 전체 조회 */
    List<CodeResponse> getCodesByGroup(CodeGroup group);

    /** cd_id(PK: Integer)로 단일 코드 조회 */
    CodeResponse getCodeById(Integer id);

    // 전체 코드 조회
    List<CodeResponse> getAllCodes();

    /** 그룹(Enum) + 코드번호로 단일 코드 조회 */
    CodeResponse getCodeByGroupAndCode(CodeGroup group, int codeValue);
}
