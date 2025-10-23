package com.samjongteamproject02.backend.dto.prediction.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FastApiPredictionRequest {

    @JsonProperty("company_id")
    private Integer companyId; // 회사 ID

    @JsonProperty("start_year")
    private Integer startYear; // 예측 시작 연도 (null이면 서버가 자동 계산)

    private Map<String, Object> features; // 입력 피처 집합 (scope1/2/3, 재무데이터 등)
}
