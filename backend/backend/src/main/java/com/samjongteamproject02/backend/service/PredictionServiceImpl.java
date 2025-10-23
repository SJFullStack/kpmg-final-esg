package com.samjongteamproject02.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Code.CodeGroup;
import com.samjongteamproject02.backend.domain.Data;
import com.samjongteamproject02.backend.domain.Prediction;
import com.samjongteamproject02.backend.domain.Prediction.Horizon;
import com.samjongteamproject02.backend.dto.prediction.request.PredictionReadRequest;
import com.samjongteamproject02.backend.dto.prediction.response.PredictionLoadResponse;
import com.samjongteamproject02.backend.repository.CodeRepository;
import com.samjongteamproject02.backend.repository.DataRepository;
import com.samjongteamproject02.backend.repository.PredictionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PredictionServiceImpl implements PredictionService {

    private final PredictionRepository predictionRepository;
    private final DataRepository dataRepository;
    private final CodeRepository codeRepository;

    // code 테이블 ENUM 그룹
    private static final CodeGroup GROUP_METRIC = CodeGroup.METRIC;
    private static final int CODE_SCOPE1 = 301;
    private static final int CODE_SCOPE2 = 302;
    private static final int CODE_SCOPE3 = 303;

    @Override
    public List<PredictionLoadResponse> getYearlyWithActuals(Integer companyId, PredictionReadRequest request) {
        Objects.requireNonNull(companyId, "companyId must not be null");

        Integer fromYear = (request != null) ? request.getFrom() : null;
        Integer toYear   = (request != null) ? request.getTo()   : null;

        // ✅ code.cd_id 는 INT → Integer 로 통일
        Integer scope1CdId = getMetricCdId(CODE_SCOPE1);
        Integer scope2CdId = getMetricCdId(CODE_SCOPE2);
        Integer scope3CdId = getMetricCdId(CODE_SCOPE3);
        List<Integer> metricTypeIds = List.of(scope1CdId, scope2CdId, scope3CdId);

        // 예측값(Y) 조회
        List<Prediction> predsY =
                predictionRepository.findByCompanyIdAndHorizonOrderByPredDateAsc(companyId, Horizon.Y);
        Map<Integer, Prediction> latestPredByYear = pickLatestPredictionPerYear(predsY);

        // 실측값 조회 (리포/메서드 시그니처 모두 Integer 기준)
        List<Data> actualRows = fetchActuals(companyId, fromYear, toYear, metricTypeIds);
        Map<Integer, BigDecimal> actual1 = sumByYearForType(actualRows, scope1CdId);
        Map<Integer, BigDecimal> actual2 = sumByYearForType(actualRows, scope2CdId);
        Map<Integer, BigDecimal> actual3 = sumByYearForType(actualRows, scope3CdId);

        // 연도 합치기 + 범위 필터
        Set<Integer> years = new HashSet<>();
        years.addAll(actual1.keySet());
        years.addAll(actual2.keySet());
        years.addAll(actual3.keySet());
        years.addAll(latestPredByYear.keySet());

        if (fromYear != null) {
            years = years.stream().filter(y -> y >= fromYear).collect(Collectors.toCollection(HashSet::new));
        }
        if (toYear != null) {
            years = years.stream().filter(y -> y <= toYear).collect(Collectors.toCollection(HashSet::new));
        }

        // 응답 조립
        List<Integer> sortedYears = years.stream().sorted().toList();
        List<PredictionLoadResponse> result = new ArrayList<>();
        for (int year : sortedYears) {
            Prediction p = latestPredByYear.get(year);
            result.add(PredictionLoadResponse.builder()
                    .year(year)
                    .scope1(actual1.get(year))
                    .scope2(actual2.get(year))
                    .scope3(actual3.get(year))
                    .predScope1(p != null ? p.getPredScope1() : null)
                    .predScope2(p != null ? p.getPredScope2() : null)
                    .predScope3(p != null ? p.getPredScope3() : null)
                    .build());
        }
        result.sort(Comparator.comparingInt(PredictionLoadResponse::getYear));
        return result;
    }

    // 선택: 단일/그룹 편의 메서드
    @Override
    public List<PredictionLoadResponse> getPredictions(Integer companyId) {
        return getYearlyWithActuals(companyId, new PredictionReadRequest()); // 기본값 위임
    }

    @Override
    public List<PredictionLoadResponse> getGroupPredictions(List<Integer> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) return List.of();
        return companyIds.stream()
                .flatMap(id -> getPredictions(id).stream())
                .toList();
    }

    /** METRIC 그룹에서 cd_code → cd_id(Integer) */
    private Integer getMetricCdId(int cdCode) {
        Code code = codeRepository.findByGroupAndCode(GROUP_METRIC, cdCode)
                .orElseThrow(() -> new IllegalArgumentException("METRIC code not found: " + cdCode));
        return code.getId().intValue();
    }

    /** 연도별 최신 예측 하나만 유지 */
    private Map<Integer, Prediction> pickLatestPredictionPerYear(List<Prediction> predictions) {
        Map<Integer, Prediction> map = new HashMap<>();
        for (Prediction p : predictions) {
            if (p.getHorizon() != Horizon.Y) continue;
            LocalDateTime t = p.getPredDate();
            if (t == null) continue;
            int y = t.getYear();
            Prediction prev = map.get(y);
            if (prev == null || prev.getPredDate().isBefore(t)) map.put(y, p);
        }
        return map;
    }

    /** 실제 데이터 조회 (from/to 필터) — typeCodes는 Integer 리스트 */
    private List<Data> fetchActuals(Integer companyId, Integer fromYear, Integer toYear, List<Integer> typeCodes) {
        if (fromYear != null && toYear != null) {
            return dataRepository.findByFile_Company_IdAndYearBetweenAndTypeCodeIn(companyId, fromYear, toYear, typeCodes);
        } else if (fromYear != null) {
            return dataRepository.findByFile_Company_IdAndTypeCodeIn(companyId, typeCodes).stream()
                    .filter(d -> d.getYear() >= fromYear)
                    .toList();
        } else if (toYear != null) {
            return dataRepository.findByFile_Company_IdAndTypeCodeIn(companyId, typeCodes).stream()
                    .filter(d -> d.getYear() <= toYear)
                    .toList();
        } else {
            return dataRepository.findByFile_Company_IdAndTypeCodeIn(companyId, typeCodes);
        }
    }

    /** 특정 지표(Integer typeCode)별 연도 합계 */
    private Map<Integer, BigDecimal> sumByYearForType(List<Data> rows, Integer typeCode) {
        Map<Integer, BigDecimal> sum = new HashMap<>();
        for (Data d : rows) {
            if (d.getTypeCode() == null || d.getValue() == null) continue;
            if (!d.getTypeCode().equals(typeCode)) continue;
            int y = d.getYear();
            sum.put(y, sum.getOrDefault(y, BigDecimal.ZERO).add(d.getValue()));
        }
        return sum;
    }
}

