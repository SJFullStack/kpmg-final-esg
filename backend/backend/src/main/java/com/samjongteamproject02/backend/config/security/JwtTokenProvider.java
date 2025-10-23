package com.samjongteamproject02.backend.config.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Map;

/**
 * JWT 생성/검증/파싱 유틸.
 * - 서명 키: application.yml의 jwt.secret(Base64 인코딩 문자열) 사용
 * - Access/Refresh 토큰의 유효기간(밀리초) 주입식 관리
 *
 * [중요]
 * jwt.secret는 최소 256bit(32바이트) 이상을 Base64로 인코딩한 문자열 권장.
 */
@Component
public class JwtTokenProvider {

    private final Key key;
    private final long accessTokenValidityMs;
    private final long refreshTokenValidityMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,                    // Base64 인코딩된 비밀키
            @Value("${jwt.access-token-validity-ms:3600000}") long accessTokenValidityMs,   // 1h
            @Value("${jwt.refresh-token-validity-ms:1209600000}") long refreshTokenValidityMs // 14d
    ) {
        // Base64 디코딩 → HMAC-SHA 서명 키 생성
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTokenValidityMs = accessTokenValidityMs;
        this.refreshTokenValidityMs = refreshTokenValidityMs;
    }

    /** access token 생성 (주요 클레임: sub=email, companyId) */
    public String createAccessToken(Integer companyId, String email) {
        return buildToken(companyId, email, accessTokenValidityMs);
    }

    /** refresh token 생성 (필요시 사용) */
    public String createRefreshToken(Integer companyId, String email) {
        return buildToken(companyId, email, refreshTokenValidityMs);
    }

    /** 공통 토큰 빌드 로직 */
    private String buildToken(Integer companyId, String email, long validityMs) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiry   = new Date(now + validityMs);

        return Jwts.builder()
                .setSubject(email) // 표준 클레임 sub = 이메일
                .addClaims(Map.of(
                        "companyId", companyId
                ))
                .setIssuedAt(issuedAt)  // 발급 시각
                .setExpiration(expiry)  // 만료 시각
                .signWith(key, SignatureAlgorithm.HS256) // HMAC-SHA256 서명
                .compact();
    }

    /** 토큰 유효성 검증(서명/만료 등) */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** 토큰의 Claims 파싱(검증 포함) */
    public Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody();
    }
}
