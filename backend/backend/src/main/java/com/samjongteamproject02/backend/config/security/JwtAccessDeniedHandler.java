package com.samjongteamproject02.backend.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 Forbidden(인가 실패) 발생 시 공통 JSON 포맷으로 응답을 내려주는 핸들러.
 * - 인증은 되었으나 해당 리소스에 접근 권한이 없는 경우 트리거됨.
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper om = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/json; charset=UTF-8");

        // 에러 상세(코드/메시지)
        ErrorResponse err = new ErrorResponse("FORBIDDEN", "접근 권한이 없습니다.");
        // 우리 서비스의 공통 응답 래퍼로 감싼다
        CommonResponse<Void> body = CommonResponse.error(HttpStatus.FORBIDDEN.value(), "인가 실패", err);

        om.writeValue(response.getWriter(), body);
    }
}
