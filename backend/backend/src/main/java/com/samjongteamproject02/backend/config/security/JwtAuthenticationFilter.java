package com.samjongteamproject02.backend.config.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

/**
 * 요청 1회당 한 번 실행되는 JWT 인증 필터.
 * - Authorization: Bearer {JWT} 헤더에서 토큰을 추출하고 유효하면 SecurityContext에 인증 정보(Principal + 권한) 저장.
 * - 이후 @PreAuthorize, hasRole 등 스프링 시큐리티 인가 로직이 동작 가능해짐.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1) Authorization 헤더에서 "Bearer ..." 형식의 토큰만 추출
        String bearer = request.getHeader(HttpHeaders.AUTHORIZATION);
        String token = null;

        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            token = bearer.substring(7);
        }

        // 2) 토큰이 있고 유효하며, 아직 SecurityContext에 인증이 안되어 있으면 직접 인증 객체 생성
        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            Claims claims = tokenProvider.getClaims(token);
            String email = claims.getSubject();

            // Integer로 우선 시도
            Integer companyId = claims.get("companyId", Integer.class);

            // 예전 토큰(Long) 대비 fallback
            if (companyId == null) {
                Number n = claims.get("companyId", Number.class);
                if (n == null) {
                    throw new IllegalArgumentException("JWT에 companyId 클레임이 없습니다.");
                }
                companyId = Math.toIntExact(n.longValue());
            }

            // 권한은 그대로
            List<SimpleGrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_USER"));

            AbstractAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            new JwtPrincipal(companyId, email), // ✅ Integer로 일치
                            null,
                            authorities
                    );
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);

        }

        // 3) 체인의 다음 필터로 진행
        filterChain.doFilter(request, response);
    }

    /** SecurityContext 에 들어갈 최소 Principal 정보 */
    public record JwtPrincipal(Integer companyId, String email) {}
}
