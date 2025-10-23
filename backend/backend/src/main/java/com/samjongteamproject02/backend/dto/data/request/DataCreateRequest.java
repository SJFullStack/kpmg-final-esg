package com.samjongteamproject02.backend.dto.data.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataCreateRequest {

    @NotNull
    private Long fileId; // file.id (BIGINT)

    @NotNull
    private List<ValueDTO> values;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValueDTO {
        @NotNull
        private Integer typeCode;        // METRIC의 cd_id (Integer)

        @NotNull
        @Digits(integer = 19, fraction = 6) // DECIMAL(25,6)과 일치
        private BigDecimal value;

        @NotNull
        private Integer year;            // 연도 (엔티티는 int, 여기선 검증 위해 Integer)
    }
}
