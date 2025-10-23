package com.samjongteamproject02.backend.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Data;
import com.samjongteamproject02.backend.domain.File;
import com.samjongteamproject02.backend.dto.data.mapper.DataMapper;
import com.samjongteamproject02.backend.dto.data.request.DataCreateRequest;
import com.samjongteamproject02.backend.dto.data.request.DataReadRequest;
import com.samjongteamproject02.backend.dto.data.request.DataUpdateRequest;
import com.samjongteamproject02.backend.dto.data.response.DataLoadResponse;
import com.samjongteamproject02.backend.repository.CodeRepository;
import com.samjongteamproject02.backend.repository.DataRepository;
import com.samjongteamproject02.backend.repository.FileRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class DataServiceImpl implements DataService {

    private final DataRepository dataRepository;
    private final FileRepository fileRepository;
    private final CodeRepository codeRepository;
    private final DataMapper dataMapper;

    // Create : 여러 데이터 한 번에 저장
    @Override
    @Transactional
    public void postMetrics(DataCreateRequest request) {
        File file = fileRepository.getReferenceById(request.getFileId());

        List<Data> entities = request.getValues().stream()
                .map(valueDto -> Data.builder()
                        // ❗ Data 엔티티는 typeCode(Integer) 필드만 존재
                        .typeCode(valueDto.getTypeCode())   // <-- DTO에 Integer typeCode가 있어야 함
                        .value(valueDto.getValue())
                        .year(valueDto.getYear())
                        .file(file)
                        .build())
                .toList();

        dataRepository.saveAll(entities);
    }

    @Override
    @Transactional
    public void updateMetrics(Integer companyId, DataUpdateRequest request) {
        // 1. 해당 회사의 특정 연도 데이터 조회
        List<Data> existingData = dataRepository.findByFile_Company_IdAndYear(companyId, request.getYear());
        
        // 2. 수정할 지표들의 typeCode 추출
        List<Integer> typeCodes = request.getMetrics().stream()
                .map(metric -> Math.toIntExact(metric.getTypeCode()))
                .toList();
        
        // 3. 기존 데이터 중 수정할 지표들만 필터링 (중복 키 처리 - 최신 데이터 우선)
        Map<Integer, Data> existingDataMap = existingData.stream()
                .filter(data -> typeCodes.contains(data.getTypeCode()))
                .collect(Collectors.groupingBy(
                    Data::getTypeCode,
                    Collectors.maxBy((d1, d2) -> {
                        if (d1.getUpdatedAt() == null && d2.getUpdatedAt() == null) return 0;
                        if (d1.getUpdatedAt() == null) return -1;
                        if (d2.getUpdatedAt() == null) return 1;
                        return d1.getUpdatedAt().compareTo(d2.getUpdatedAt());
                    })
                ))
                .entrySet().stream()
                .filter(entry -> entry.getValue().isPresent())
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getValue().get()
                ));
        
        // 4. 각 지표별로 값 업데이트
        List<Data> updatedDataList = request.getMetrics().stream()
                .map(metric -> {
                    Integer typeCode = Math.toIntExact(metric.getTypeCode());
                    Data existingDataItem = existingDataMap.get(typeCode);
                    
                    if (existingDataItem != null) {
                        // 기존 데이터가 있으면 값만 업데이트
                        existingDataItem.setValue(metric.getValue());
                        return existingDataItem;
                    } else {
                        // 기존 데이터가 없으면 새로 생성 (기본 파일 사용)
                        File defaultFile = fileRepository.findByCompany_Id(companyId).stream()
                                .findFirst()
                                .orElseThrow(() -> new IllegalArgumentException("회사의 파일을 찾을 수 없습니다."));
                        
                        return Data.builder()
                                .typeCode(typeCode)
                                .value(metric.getValue())
                                .year(request.getYear())
                                .file(defaultFile)
                                .build();
                    }
                })
                .toList();
        
        // 5. 데이터베이스에 저장
        dataRepository.saveAll(updatedDataList);
    }


    // Read : 회사 ID, 연도 범위, 지표 리스트 조건 조회
    @Override
    @Transactional(readOnly = true)
    public List<DataLoadResponse> getMetrics(DataReadRequest request) {
        List<Data> result;

        if (request.getFrom() != 0 && request.getTo() != 0
                && request.getMetrics() != null && !request.getMetrics().isEmpty()) {
            // ❗ Repository 메서드명/파라미터 타입과 정확히 일치
            result = dataRepository.findByFile_Company_IdAndYearBetweenAndTypeCodeIn(
                    request.getCompanyId(),
                    request.getFrom(),
                    request.getTo(),
                    request.getMetrics()                 // List<Integer>
            );
        } else if (request.getFrom() != 0 && request.getTo() != 0) {
            result = dataRepository.findByFile_Company_IdAndYearBetween(
                    request.getCompanyId(),
                    request.getFrom(),
                    request.getTo()
            );
        } else if (request.getMetrics() != null && !request.getMetrics().isEmpty()) {
            result = dataRepository.findByFile_Company_IdAndTypeCodeIn(
                    request.getCompanyId(),
                    request.getMetrics()
            );
        } else {
            result = dataRepository.findByFile_Company_Id(request.getCompanyId());
        }

        // Code 정보를 한 번에 조회
        List<Integer> typeCodes = result.stream()
                .map(Data::getTypeCode)
                .distinct()
                .toList();
        
        Map<Integer, Code> codeMap = codeRepository.findAllById(typeCodes)
                .stream()
                .collect(Collectors.toMap(Code::getId, code -> code));

        // Data를 DataLoadResponse로 변환하면서 Code 정보 포함
        return result.stream()
                .map(data -> {
                    Code code = codeMap.get(data.getTypeCode());
                    return DataLoadResponse.builder()
                            .items(List.of(DataLoadResponse.ItemDTO.builder()
                                    .codeInfo(code != null ? 
                                            DataLoadResponse.CodeInfo.builder()
                                                    .cdId(code.getId())
                                                    .cdGroup(DataLoadResponse.CodeGroup.valueOf(code.getGroup().name()))
                                                    .cdCode(code.getCode())
                                                    .cdName(code.getName())
                                                    .build() :
                                            DataLoadResponse.CodeInfo.builder()
                                                    .cdId(data.getTypeCode())
                                                    .cdGroup(DataLoadResponse.CodeGroup.METRIC)
                                                    .cdCode(0)
                                                    .cdName("")
                                                    .build())
                                    .year(data.getYear())
                                    .value(data.getValue())
                                    .fileId(data.getFile().getId())
                                    .createdAt(data.getCreatedAt())
                                    .updatedAt(data.getUpdatedAt())
                                    .build()))
                            .build();
                })
                .toList();
    }
}
