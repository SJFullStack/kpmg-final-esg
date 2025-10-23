package com.samjongteamproject02.backend.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 메인 설정.
 * - 세션 미사용(STATELESS) + CSRF 비활성화 → 전형적인 REST API 형태
 * - JWT 필터를 UsernamePasswordAuthenticationFilter 이전에 삽입
 * - 인증/인가 실패를 공통 JSON 응답으로 처리(401/403 핸들러)
 * - 공개 URL(스웨거, 회원가입/로그인/리프레시)과 보호 URL 구분
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // 401/403 공통 응답을 위한 핸들러
    private final JwtAuthenticationEntryPoint authenticationEntryPoint; // 401
    private final JwtAccessDeniedHandler     accessDeniedHandler;       // 403

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // REST API 기본 셋업
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

             // ⬇️ 추가: 인증/인가 실패를 공통 JSON 포맷으로
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )

            // URL 인가 정책
            .authorizeHttpRequests(auth -> auth
                // Swagger 문서 공개
                .requestMatchers(
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()
                
                // ✅ Code API 전체 공개 (요청사항)
                .requestMatchers("/api/code/**").permitAll()

                 // 회사 가입/로그인 오픈
                .requestMatchers(HttpMethod.POST,
                    "/api/company/signup",        // 통합 가입 엔드포인트
                    "/api/company/signup/hq",     // 모회사
                    "/api/company/signup/child",  // 자회사(승인대기)
                    "/api/company/signin",        // 로그인
                    "/api/auth/refresh"           // 토큰 재발급(있다면)
                ).permitAll()
                
                // 그 외는 인증 필요
                .anyRequest().authenticated()
            )

            // JWT 필터를 체인에 등록(사용자명/비번 인증 필터보다 앞에)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * (선택) AuthenticationManager 주입용.
     * - 폼 로그인/커스텀 인증로직 필요 시 활용.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
