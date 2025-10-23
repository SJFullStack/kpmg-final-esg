package com.samjongteamproject02.backend.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 401 Unauthorized(인증 실패/미인증) 발생 시 공통 JSON 포맷으로 응답을 내려주는 엔트리포인트.
 * - 인증 토큰이 없거나, 만료/무효 등으로 인증 자체가 안된 경우 트리거됨.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper om = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         org.springframework.security.core.AuthenticationException authException) throws IOException {

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json; charset=UTF-8");

        ErrorResponse err = new ErrorResponse("UNAUTHORIZED", "인증이 필요합니다.");
        CommonResponse<Void> body = CommonResponse.error(HttpStatus.UNAUTHORIZED.value(), "인증 실패", err);

        om.writeValue(response.getWriter(), body);
    }
}
