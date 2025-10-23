package com.samjongteamproject02.backend.config.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 현재 쓰레드 로컬 요청 컨텍스트에서 Authorization 헤더의 Bearer 토큰을 읽고,
 * JwtTokenProvider로 검증/파싱한 뒤 이메일/회사ID를 간편히 꺼내는 유틸.
 *
 * [주의]
 * 컨트롤러/서비스 내에서 SecurityContextHolder의 Authentication을 직접 꺼내는 방법도 있음.
 * 이 유틸은 헤더에서 바로 파싱하는 경량 접근 방식.
 */
@Component
@RequiredArgsConstructor
public class SecurityUtil {

    private final JwtTokenProvider jwtTokenProvider;

    /** 현재 요청의 Authorization 헤더에서 Bearer 토큰 추출 */
    private String resolveTokenFromHeader() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes sra)) {
            return null;
        }
        HttpServletRequest req = sra.getRequest();
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) return null;
        return header.substring(7);
    }

    /** 유효한 토큰이면 Claims, 아니면 null */
    public Claims getClaimsOrNull() {
        String token = resolveTokenFromHeader();
        if (token == null) return null;
        if (!jwtTokenProvider.validateToken(token)) return null;
        return jwtTokenProvider.getClaims(token);
    }

    /** 현재 로그인 사용자의 이메일(sub) 또는 null */
    public String getCurrentEmailOrNull() {
        Claims claims = getClaimsOrNull();
        return (claims == null) ? null : claims.getSubject(); // sub = email
    }

    /** 현재 로그인 사용자의 companyId 또는 null */
    public Integer getCurrentCompanyIdOrNull() {
        Claims claims = getClaimsOrNull();
        if (claims == null) return null;
        Object raw = claims.get("companyId");
        if (raw == null) return null;
        if (raw instanceof Number n) return n.intValue(); // ✅ int로 변환
        try {
            return Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** companyId가 필수인 경우(없으면 IllegalStateException 던짐) */
    public Integer requireCompanyId() {
        Integer cid = getCurrentCompanyIdOrNull();
        if (cid == null) {
            throw new IllegalStateException("인증 정보(companyId)가 없습니다.");
        }
        return cid;
    }
}
