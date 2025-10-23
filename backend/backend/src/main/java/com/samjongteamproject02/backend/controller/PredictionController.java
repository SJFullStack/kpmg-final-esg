package com.samjongteamproject02.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.samjongteamproject02.backend.dto.prediction.response.PredictionLoadResponse;
import com.samjongteamproject02.backend.service.PredictionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prediction")
public class PredictionController {

    private final PredictionService predictionService;

    @GetMapping("/{companyId}")
    public ResponseEntity<List<PredictionLoadResponse>> getPredictions(
            @PathVariable Integer companyId) {
        return ResponseEntity.ok(predictionService.getPredictions(companyId));
    }

    @PostMapping("/group")
    public ResponseEntity<List<PredictionLoadResponse>> getGroupPredictions(
            @RequestBody List<Long> ids) {
        // DB/company.id가 INT이므로 서비스엔 Integer로 전달
        List<Integer> intIds = (ids == null) ? List.of() : ids.stream().map(Long::intValue).toList();
        return ResponseEntity.ok(predictionService.getGroupPredictions(intIds));
    }

}
