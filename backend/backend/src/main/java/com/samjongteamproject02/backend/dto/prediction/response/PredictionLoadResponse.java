package com.samjongteamproject02.backend.dto.prediction.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionLoadResponse {

    private Integer companyId;              // 회사 ID
    private String companyName;          // 회사 이름

    private Long fileId;                 // 데이터 파일 ID
    private Integer year;                // 데이터 연도

    private BigDecimal scope1;           // 실제 배출량 (Scope 1)
    private BigDecimal scope2;           // 실제 배출량 (Scope 2)
    private BigDecimal scope3;           // 실제 배출량 (Scope 3)

    private LocalDateTime predDate;      // 예측 수행 일자
    private BigDecimal predScope1;       // 예측 배출량 (Scope 1)
    private BigDecimal predScope2;       // 예측 배출량 (Scope 2)
    private BigDecimal predScope3;       // 예측 배출량 (Scope 3)
}
