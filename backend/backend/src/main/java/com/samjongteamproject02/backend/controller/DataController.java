package com.samjongteamproject02.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.data.request.DataCreateRequest;
import com.samjongteamproject02.backend.dto.data.request.DataReadRequest;
import com.samjongteamproject02.backend.dto.data.request.DataUpdateRequest;
import com.samjongteamproject02.backend.dto.data.response.DataLoadResponse;
import com.samjongteamproject02.backend.service.DataService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter; // ✅ 누락되면 컴파일 에러
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/data")
public class DataController {

    private final DataService dataService;

    /** ESG 지표 데이터 저장 */
    @PostMapping
    public ResponseEntity<CommonResponse<Void>> postMetrics(
            @Valid @RequestBody DataCreateRequest request
    ) {
        dataService.postMetrics(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "데이터 저장 완료"));
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<CommonResponse<Void>> putMetrics(
            @PathVariable("companyId") Integer companyId,
            @Valid @RequestBody DataUpdateRequest request
    ) {
        dataService.updateMetrics(companyId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "데이터 수정 완료"));
    }

    // 특정 회사 데이터 조회
    @GetMapping("/{companyId}")
    @Operation(summary = "회사 데이터 조회", description = "특정 회사의 데이터 조회. 연도 범위를 지정할 수 있습니다.")
    public ResponseEntity<List<DataLoadResponse>> getMetrics(
            @Parameter(description = "조회할 회사 ID", example = "1")
            @PathVariable(name = "companyId") Integer companyId,    // ❗ Integer로 통일
            @Parameter(description = "조회 시작 연도", example = "2020")
            @RequestParam(name = "from", required = false, defaultValue = "0") int from,
            @Parameter(description = "조회 종료 연도", example = "2025")
            @RequestParam(name = "to", required = false, defaultValue = "0") int to
    ) {
        DataReadRequest request = new DataReadRequest();
        request.setCompanyId(companyId);
        request.setFrom(from);
        request.setTo(to);

        List<DataLoadResponse> response = dataService.getMetrics(request);
        return ResponseEntity.ok(response);
    }

    // // 특정 회사 데이터 수정
    // @PutMapping("/{companyId}")
    // @Operation(summary = "회사 데이터 수정", description = "특정 회사의 연도별 지표값 수정")
    // public ResponseEntity<List<DataLoadResponse>> updateMetrics(
    //         @PathVariable("companyId") Integer companyId,            // ❗ Integer로 통일
    //         @Valid @RequestBody DataUpdateRequest request
    // ) {
    //     List<DataLoadResponse> updated = dataService.updateMetrics(companyId, request);
    //     return ResponseEntity.ok(updated);
    // }
}
