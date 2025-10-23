package com.samjongteamproject02.backend.repository;

import com.samjongteamproject02.backend.domain.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    // 회사 ID와 Horizon(예측 단위: Y, M 등)으로 예측 데이터 조회
    List<Prediction> findByCompanyIdAndHorizonOrderByPredDateAsc(Integer companyId, Prediction.Horizon horizon);

    // 회사 ID로 모든 예측 데이터 조회
    List<Prediction> findByCompanyId(Integer companyId);

    // 회사 ID와 기간(from ~ to)으로 예측 데이터 조회
    List<Prediction> findByCompanyIdAndPredDateBetween(
            Integer companyId,
            LocalDateTime from,
            LocalDateTime to
    );
}

