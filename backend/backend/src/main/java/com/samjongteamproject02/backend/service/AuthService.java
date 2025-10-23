package com.samjongteamproject02.backend.service;

import com.samjongteamproject02.backend.dto.auth.request.RefreshTokenRequest;
import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;

/**
 * 인증/인가 관련 서비스 인터페이스
 * - JWT 토큰 재발급(refresh → new access) 기능 제공
 */
public interface AuthService {

    /**
     * Refresh Token 검증 후 새로운 Access Token 발급
     * @param request RefreshTokenRequest (refresh token 포함)
     * @return TokenResponse (새로운 access + 기존 refresh 포함)
     */
    TokenResponse refresh(RefreshTokenRequest request);

}
