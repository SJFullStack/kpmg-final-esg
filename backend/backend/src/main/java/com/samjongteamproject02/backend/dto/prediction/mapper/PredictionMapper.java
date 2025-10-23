package com.samjongteamproject02.backend.dto.prediction.mapper;

import com.samjongteamproject02.backend.domain.Prediction;
import com.samjongteamproject02.backend.dto.prediction.response.PredictionLoadResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PredictionMapper {

    // Prediction 엔티티 → PredictionLoadResponse
    // company(연관) → companyId(Integer)로 경로 매핑
    @Mapping(source = "company.id", target = "companyId")
    // predScope1/2/3, year 등은 이름 같으면 자동 매핑됨
    @Mapping(target = "companyName", ignore = true)
    @Mapping(target = "fileId", ignore = true)
    @Mapping(target = "scope1", ignore = true)
    @Mapping(target = "scope2", ignore = true)
    @Mapping(target = "scope3", ignore = true)
    @Mapping(target = "year", expression = "java(entity.getPredDate().getYear())")
    PredictionLoadResponse toResponse(Prediction entity);
}
