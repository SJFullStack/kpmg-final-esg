package com.samjongteamproject02.backend.dto.common.response;

import com.samjongteamproject02.backend.domain.Code; // enum CodeGroup 가져오기
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeResponse {
    private int cdId;
    private Code.CodeGroup cdGroup; // String → Enum 변경
    private int cdCode;
    private String cdName;
}
