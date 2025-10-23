package com.samjongteamproject02.backend.dto.data.request;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataUpdateRequest {
    private int year; // 수정할 연도
    private List<MetricValue> metrics; // 수정할 지표 리스트

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MetricValue {
        private Long typeCode;    // 어떤 지표인지 (scope1/2/3)
        private BigDecimal value; // 수정할 값
    }
}
