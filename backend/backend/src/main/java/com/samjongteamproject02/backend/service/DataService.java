package com.samjongteamproject02.backend.service;

import java.util.List;

import com.samjongteamproject02.backend.dto.data.request.DataCreateRequest;
import com.samjongteamproject02.backend.dto.data.request.DataReadRequest;
import com.samjongteamproject02.backend.dto.data.request.DataUpdateRequest;
import com.samjongteamproject02.backend.dto.data.response.DataLoadResponse;

public interface DataService {

    // Create → 여러 데이터 저장
    void postMetrics(DataCreateRequest request);

    // Read → 조건별 데이터 조회
    List<DataLoadResponse> getMetrics(DataReadRequest request);

    // Update → 특정 연도의 지표 데이터 수정
    void updateMetrics(Integer companyId, DataUpdateRequest request);
}
