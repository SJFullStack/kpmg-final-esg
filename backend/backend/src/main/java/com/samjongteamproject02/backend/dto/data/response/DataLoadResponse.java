package com.samjongteamproject02.backend.dto.data.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@Builder
public class DataLoadResponse {
    private List<ItemDTO> items;

    @Getter
    @ToString
    @Builder
    public static class ItemDTO {
        private CodeInfo codeInfo;          
        private int year;
        private BigDecimal value;
        private Long fileId;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter
    @ToString
    @Builder
    public static class CodeInfo {
        private Integer cdId;
        private CodeGroup cdGroup;          // 도메인 enum 재사용
        private int cdCode;
        private String cdName;
    }

    @Getter
    @ToString
    public enum CodeGroup {
        COMPANY_TIER, // 회사 차수
        DATA_TYPE,    // 데이터 유형
        METRIC,       // 지표 코드
        STATUS,       // 승인 상태
        INDUSTRY      // 산업 분류
    }
}
