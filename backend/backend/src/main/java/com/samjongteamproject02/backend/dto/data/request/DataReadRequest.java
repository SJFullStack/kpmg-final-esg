package com.samjongteamproject02.backend.dto.data.request;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataReadRequest {

    @NotNull
    private Integer companyId;   // 회사 ID (INT)

    // 0이면 미지정으로 취급 (서비스에서 분기)
    private int from;            // 시작 연도
    private int to;              // 끝 연도

    // 리포지토리 메서드가 List<Integer>를 받으므로 일치시킴
    private List<Integer> metrics; // 지표 코드 리스트
}
