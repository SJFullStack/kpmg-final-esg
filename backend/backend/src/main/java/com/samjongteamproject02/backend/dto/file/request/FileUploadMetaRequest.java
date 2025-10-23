package com.samjongteamproject02.backend.dto.file.request;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class FileUploadMetaRequest {
    private String remark; // 비고(옵션) — 엔티티에 필드가 없으면 사용 안 함
}
