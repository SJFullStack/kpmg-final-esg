package com.samjongteamproject02.backend.dto.file.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FileItemResponse {
    private Long id;
    private Long companyId;
    private String name;
    private String mimeType;
    private String extension;
    private Long size;
    private String checksum;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
