package com.samjongteamproject02.backend.dto.prediction.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PredictionReadRequest {
    private Integer companyId; // 회사 ID
    private int from;       // 조회 시작 연도
    private int to;         // 조회 끝 연도
}
