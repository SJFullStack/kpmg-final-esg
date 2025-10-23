package com.samjongteamproject02.backend.dto.file.mapper;

import com.samjongteamproject02.backend.domain.File;
import com.samjongteamproject02.backend.dto.file.response.FileItemResponse;
import com.samjongteamproject02.backend.dto.file.response.FileListResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * 업로드 파일 엔티티 <-> DTO 변환 매퍼 (MapStruct 기반).
 * - DB 엔티티(File) → API 응답 DTO(FileItemResponse, FileListResponse) 매핑 담당.
 * - MapStruct가 빌드 시점에 구현체를 자동 생성하므로, 서비스/컨트롤러에서 간단히 주입받아 사용 가능.
 *
 * [사용 예시]
 *   FileItemResponse dto = fileMapper.toItem(fileEntity);
 *   FileListResponse list = fileMapper.toList(fileEntities);
 */
@Mapper(componentModel = "spring") // 스프링 빈으로 등록 → @Autowired / 생성자 주입 가능
public interface FileMapper {

    /**
     * 단일 File 엔티티 → FileItemResponse DTO 매핑
     * - source(엔티티 필드명) → target(DTO 필드명)
     * - company.id → companyId 로 변환(중첩 매핑)
     */
    @Mapping(source = "id",         target = "id")
    @Mapping(source = "company.id", target = "companyId")
    @Mapping(source = "name",       target = "name")
    @Mapping(source = "mimeType",   target = "mimeType")
    @Mapping(source = "extension",  target = "extension")
    @Mapping(source = "size",       target = "size")
    @Mapping(source = "checksum",   target = "checksum")
    @Mapping(source = "createdAt",  target = "createdAt")
    @Mapping(source = "updatedAt",  target = "updatedAt")
    FileItemResponse toItem(File file);

    /**
     * 여러 File 엔티티 → FileListResponse (아이템 목록 포함) 변환
     * - Stream + toItem() 매핑 활용
     */
    default FileListResponse toList(List<File> files) {
        return FileListResponse.builder()
                .items(files.stream().map(this::toItem).toList())
                .build();
    }
}
