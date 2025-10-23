package com.samjongteamproject02.backend.dto.common.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonResponse<T> {

    private MetaResponse meta;   // 항상 포함
    private T data;              // 성공 시
    private ErrorResponse error; // 실패 시

    // 성공 응답 (data 포함/에러 null)
    public static <T> CommonResponse<T> success(int status, String message, T data) {
        return CommonResponse.<T>builder()
                .meta(MetaResponse.of(status, message))
                .data(data)
                .error(null)
                .build();
    }

    // 성공 시 success 반환
    public static <T> CommonResponse<T> success(int status, String message) {
        return CommonResponse.<T>builder()
                .meta(MetaResponse.of(status, message))
                .data(null)
                .error(null)
                .build();
    }

    // 실패 시 error 반환
    public static <T> CommonResponse<T> error(int status, String message, ErrorResponse errorResponse) {
        return CommonResponse.<T>builder()
                .meta(MetaResponse.of(status, message))
                .data(null)
                .error(errorResponse)
                .build();
    }

}
