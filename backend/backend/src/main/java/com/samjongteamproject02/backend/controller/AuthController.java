package com.samjongteamproject02.backend.controller;

import com.samjongteamproject02.backend.dto.auth.request.RefreshTokenRequest;
import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Refresh Token 기반으로 새로운 Access Token 발급
     * - 요청: RefreshTokenRequest(JSON body)
     * - 응답: TokenResponse(Access + Refresh 토큰)
     * - 실패: 401(만료/위조), 400(유효하지 않은 요청)
     */
    @PostMapping("/refresh")
    public ResponseEntity<CommonResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse token = authService.refresh(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "토큰 재발급 성공", token));
    }
}
