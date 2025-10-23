package com.samjongteamproject02.backend.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "file")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class File {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // PK

    @Column(nullable = false)
    private String name; // 파일명

    @Column(name = "mime_type")
    private String mimeType; // MIME 타입 (예: text/csv, application/vnd.ms-excel)

    @Column
    private String extension; // 확장자 (예: csv, xlsx)

    @Column(nullable = false)
    private Long size; // 파일 크기 (바이트 단위)

    @Column(nullable = false, length = 64)
    private String checksum; // 파일 내용 해시 (중복 업로드 방지)

    @Lob
    @Column
    private byte[] content; // 파일 바이너리 (선택: DB에 직접 저장할 경우)

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt; // 업로드 시각

    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt; // 수정 시각

    // 회사와의 매핑: 여러 파일(File) → 하나의 회사(Company)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}
