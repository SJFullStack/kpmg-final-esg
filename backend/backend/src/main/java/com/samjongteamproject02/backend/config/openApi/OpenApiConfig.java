package com.samjongteamproject02.backend.config.openApi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger(OpenAPI) 기본 설정.
 * - 문서 제목/설명/버전
 * - JWT Bearer 보안 스키마(bearerAuth) 등록
 * - 기본 SecurityRequirement에 bearerAuth 적용 → 모든 API에 "Authorize" 버튼으로 JWT 주입 가능
 *
 * [사용법]
 * Swagger UI → 우측 상단 "Authorize" → "Bearer {토큰}" 형태로 입력(예: Bearer eyJhbGciOi...).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI baseOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("ESG Platform API")               // 문서 제목
                .description("ESG 회사 정보/평가 서비스 백엔드 API") // 문서 설명
                .version("v0.1.0"))                      // 문서 버전
            .components(new Components()
                // Swagger가 인식할 JWT Bearer 인증 스키마 등록
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)  // HTTP 인증
                        .scheme("bearer")                // Bearer 방식
                        .bearerFormat("JWT")))           // JWT 포맷 명시(표시용)
            // 모든 API 요청에 'bearerAuth' 요구(개별 엔드포인트에서 @SecurityRequirement로 오버라이드 가능)
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
