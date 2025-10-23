package com.samjongteamproject02.backend.dto.common.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API 공통 응답에 포함되는 메타 정보 DTO.
 * - 클라이언트에게 상태 코드와 메시지를 전달하기 위해 사용.
 * - CommonResponse<T> 의 일부로 포함되어, 데이터와 함께 응답 구조를 통일시킴.
 *
 * [필드]
 *  - status : HTTP 상태 코드 (예: 200, 201, 400, 401, 500)
 *  - message : 처리 결과 메시지 ("조회 성공", "등록 완료", "에러 발생" 등)
 *
 * [사용 예시]
 *  CommonResponse.success(200, "조회 성공", data);
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetaResponse {

    /** HTTP 상태 코드 (예: 200 OK, 404 Not Found 등) */
    private int status;

    /** 처리 결과 메시지 (성공/실패/에러 설명) */
    private String message;

    /**
     * 정적 팩토리 메서드: MetaResponse 객체 생성
     * @param status HTTP 상태 코드
     * @param message 응답 메시지
     * @return MetaResponse 인스턴스
     */
    public static MetaResponse of(int status, String message) {
        return MetaResponse.builder()
                .status(status)
                .message(message)
                .build();
    }
}
