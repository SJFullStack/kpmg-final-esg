package com.samjongteamproject02.backend.service;

import com.samjongteamproject02.backend.config.security.JwtTokenProvider;
import com.samjongteamproject02.backend.domain.Company;
import com.samjongteamproject02.backend.dto.auth.request.RefreshTokenRequest;
import com.samjongteamproject02.backend.dto.auth.response.TokenResponse;
import com.samjongteamproject02.backend.repository.CompanyRepository;
import io.jsonwebtoken.Claims;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtTokenProvider jwtTokenProvider; // JWT 생성/검증 유틸
    private final CompanyRepository companyRepository; // 회사 정보 확인용

    @Value("${jwt.access-token-validity-ms:3600000}")
    private long accessValidity; // Access Token 유효기간(ms)

    @Override
    public TokenResponse refresh(RefreshTokenRequest request) {
        String refresh = request.getRefreshToken();

        // 1) refresh 유효성
        if (!jwtTokenProvider.validateToken(refresh)) {
            throw new IllegalArgumentException("유효하지 않은 리프레시 토큰입니다.");
        }

        // 2) 토큰 Claims 추출
        Claims claims = jwtTokenProvider.getClaims(refresh);

        // email은 그대로 subject에서 꺼내면 됩니다.
        String email = claims.getSubject();

        // companyId는 Integer 고정
        Integer companyId = claims.get("companyId", Integer.class);

        // 혹시 null이거나 ClassCastException이 날 수 있으니 fallback 처리
        if (companyId == null) {
            Number n = claims.get("companyId", Number.class);
            if (n == null) {
                throw new IllegalArgumentException("JWT에 companyId 클레임이 없습니다.");
            }
            companyId = Math.toIntExact(n.longValue()); // Long으로 들어온 토큰까지 호환
        }

        // 3) DB 회사 정보 검증
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("회사 정보를 찾을 수 없습니다."));
        if (!email.equals(company.getEmail())) {
            throw new IllegalArgumentException("토큰 정보가 계정과 일치하지 않습니다.");
        }

        // 4) 새 Access Token 발급 (refresh는 그대로 반환)
        String newAccess = jwtTokenProvider.createAccessToken(company.getId(), company.getEmail());

        return TokenResponse.builder()
                .accessToken(newAccess)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresIn(accessValidity)
                .build();
    }
}
