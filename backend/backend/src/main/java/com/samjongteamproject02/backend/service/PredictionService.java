package com.samjongteamproject02.backend.service;

import java.util.List;

import com.samjongteamproject02.backend.dto.prediction.request.PredictionReadRequest; // 조회 요청 DTO
import com.samjongteamproject02.backend.dto.prediction.response.PredictionLoadResponse; // 연도별 실측+예측 응답 DTO

public interface PredictionService {
    // 회사별 연도 구간 실측+예측 조회
    List<PredictionLoadResponse> getYearlyWithActuals(Integer companyId, PredictionReadRequest request);

    // 추가: 단일 회사 “기본 조회”(컨트롤러에서 자주 씀)
    List<PredictionLoadResponse> getPredictions(Integer companyId);

    // 추가: 여러 회사 묶음 조회
    List<PredictionLoadResponse> getGroupPredictions(List<Integer> companyIds);
}
