package com.samjongteamproject02.backend.dto.file.request;

import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * Swagger에서 멀티파트 폼을 올바르게 생성하게 하기 위한 업로드 폼 DTO.
 * - file: 반드시 type=string, format=binary 로 선언
 * - meta: JSON 문자열로 받아 서비스 내부에서 파싱
 */
@Getter @Setter @NoArgsConstructor
public class FileUploadForm {

    @Schema(type = "string", format = "binary", description = "업로드할 파일")
    private MultipartFile file;

    @Schema(description = "부가정보(JSON 문자열). 예: {\"remark\":\"string\"}")
    private String meta;
}

