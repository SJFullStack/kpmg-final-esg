package com.samjongteamproject02.backend.controller;

import com.samjongteamproject02.backend.config.security.JwtAuthenticationFilter;
import com.samjongteamproject02.backend.dto.common.response.CommonResponse;
import com.samjongteamproject02.backend.dto.file.request.FileUploadForm;
import com.samjongteamproject02.backend.dto.file.request.FileUploadMetaRequest;
import com.samjongteamproject02.backend.dto.file.response.FileItemResponse;
import com.samjongteamproject02.backend.dto.file.response.FileListResponse;
import com.samjongteamproject02.backend.service.FileService;

import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /** 업로드 (CSV/XLS/XLSX만 허용, 내용 기반 checksum 중복 방지) */
    @PostMapping(
        value = "/{companyId}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CommonResponse<FileItemResponse>> upload(
            @PathVariable Integer companyId,
            @ModelAttribute FileUploadForm form // ⬅️ 핵심 변경: @RequestPart → @ModelAttribute
    ) {
        guardCompany(companyId);

        // 파일/메타 추출
        MultipartFile file = form.getFile();
        String metaJson = form.getMeta();

        // metaJson을 기존 DTO로 파싱(선택)
        FileUploadMetaRequest meta = new FileUploadMetaRequest();
        if (metaJson != null && !metaJson.isBlank()) {
            try {
                meta = new com.fasterxml.jackson.databind.ObjectMapper()
                        .readValue(metaJson, FileUploadMetaRequest.class);
            } catch (Exception ignore) {
                // 필요하면 적절한 예외 처리/검증 추가
            }
        }

        FileItemResponse result = fileService.upload(companyId, file, meta);

        // 생성 의미면 201 권장
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.success(HttpStatus.CREATED.value(), "파일 업로드 성공", result));
    }


    /** 목록 조회 */
    @GetMapping("/{companyId}")
    public ResponseEntity<CommonResponse<FileListResponse>> list(@PathVariable Integer companyId) {
        guardCompany(companyId);
        FileListResponse result = fileService.list(companyId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "파일 목록 조회 성공", result));
    }

    /** 삭제 */
    @DeleteMapping("/{companyId}/{fileId}")
    public ResponseEntity<CommonResponse<Void>> delete(
            @PathVariable Integer companyId,
            @PathVariable Long fileId
    ) {
        guardCompany(companyId);
        fileService.delete(companyId, fileId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(CommonResponse.success(HttpStatus.OK.value(), "파일 삭제 성공"));
    }

    /** 파일 다운로드 */
    @GetMapping("/{companyId}/{fileId}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable Integer companyId,
            @PathVariable Long fileId
    ) {
        guardCompany(companyId);

        // 서비스에서 메타 + 바이트 수령
        var fc = fileService.getContent(companyId, fileId);

        // 파일명(UTF-8) Content-Disposition 세팅
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fc.name, StandardCharsets.UTF_8)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(disposition);
        headers.setContentType(MediaType.parseMediaType(fc.mimeType));
        headers.setContentLength(fc.size);
        // 캐싱/검증용 헤더(옵션)
        headers.setETag('"' + fc.checksum + '"');
        if (fc.lastModified != null) {
            ZonedDateTime zdt = fc.lastModified.atZone(ZoneId.systemDefault());
            headers.setLastModified(Date.from(zdt.toInstant()).getTime());
        }

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(fc.bytes);
    }

    /** 토큰의 companyId와 요청 companyId 일치 검사 (간단 가드) */
    private void guardCompany(Integer companyId) {
        Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (p instanceof JwtAuthenticationFilter.JwtPrincipal jp) {
            // jp.companyId()가 Long 이라면 이렇게 비교
            if (!jp.companyId().equals(companyId.longValue())) {
                throw new IllegalArgumentException("요청한 회사ID가 토큰 정보와 일치하지 않습니다.");
            }
        }
    }

}
