package com.samjongteamproject02.backend.service;

import com.samjongteamproject02.backend.dto.file.request.FileUploadMetaRequest;
import com.samjongteamproject02.backend.dto.file.response.FileItemResponse;
import com.samjongteamproject02.backend.dto.file.response.FileListResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileItemResponse upload(Integer companyId, MultipartFile file, FileUploadMetaRequest meta);

    FileListResponse list(Integer companyId);

    void delete(Integer companyId, Long fileId);

    // ⬇️ 추가: 다운로드용 메타 + 바이트
    FileContent getContent(Integer companyId, Long fileId);

    /** 다운로드 전달용 내부 DTO */
    final class FileContent {
        public final String name;
        public final String mimeType;
        public final long   size;
        public final String checksum;
        public final java.time.LocalDateTime lastModified;
        public final byte[] bytes;

        public FileContent(String name, String mimeType, long size, String checksum,
                           java.time.LocalDateTime lastModified, byte[] bytes) {
            this.name = name;
            this.mimeType = mimeType;
            this.size = size;
            this.checksum = checksum;
            this.lastModified = lastModified;
            this.bytes = bytes;
        }
    }
}
