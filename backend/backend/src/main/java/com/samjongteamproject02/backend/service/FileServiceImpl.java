package com.samjongteamproject02.backend.service;

import com.samjongteamproject02.backend.domain.Company;
import com.samjongteamproject02.backend.domain.File;
import com.samjongteamproject02.backend.dto.file.mapper.FileMapper;
import com.samjongteamproject02.backend.dto.file.request.FileUploadMetaRequest;
import com.samjongteamproject02.backend.dto.file.response.FileItemResponse;
import com.samjongteamproject02.backend.dto.file.response.FileListResponse;
import com.samjongteamproject02.backend.repository.CompanyRepository;
import com.samjongteamproject02.backend.repository.FileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_EXT = Set.of("csv", "xls", "xlsx");
    private static final Set<String> ALLOWED_MIME = Set.of(
            "text/csv",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private final CompanyRepository companyRepository;
    private final FileRepository fileRepository;
    private final FileMapper fileMapper;

    @Override
    public FileItemResponse upload(Integer companyId, MultipartFile mf, FileUploadMetaRequest meta) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new EntityNotFoundException("회사 정보를 찾을 수 없습니다."));

        // 1) 내용 바이트 획득 (DB 저장 및 체크섬 계산에 사용)
        byte[] contentBytes = readAllBytes(mf);

        // 2) 허용 타입/확장자 검증
        String origName  = mf.getOriginalFilename();
        String mimeType  = mf.getContentType();
        String extension = extractExtension(origName);

        if (!isAllowed(extension, mimeType)) {
            throw new IllegalArgumentException("허용되지 않은 파일 형식입니다. (CSV/XLS/XLSX만 가능)");
        }

        // 3) 체크섬 계산 (내용 기준)
        String checksum = computeSha256Hex(contentBytes);

        // 4) 회사별 중복 방지
        if (fileRepository.existsByCompany_IdAndChecksum(companyId, checksum)) {
            throw new IllegalArgumentException("이미 동일한 내용의 파일이 업로드되어 있습니다.(checksum 중복)");
        }

        // 5) 엔티티 저장 (DB BLOB에 content 저장)
        File entity = File.builder()
                .company(company)
                .name(origName)
                .mimeType(mimeType)
                .extension(extension)
                .size(mf.getSize())
                .checksum(checksum)
                .content(contentBytes)
                .build();
        fileRepository.save(entity);

        return fileMapper.toItem(entity);
    }

    @Override
    public FileContent getContent(Integer companyId, Long fileId) {
        File file = fileRepository.findByIdAndCompany_Id(companyId, fileId)
                .orElseThrow(() -> new EntityNotFoundException("파일을 찾을 수 없습니다."));

        if (file.getContent() == null) {
          throw new IllegalArgumentException("파일 내용이 존재하지 않습니다.");
        }

        return new FileContent(
                file.getName(),
                // MIME이 없을 수 있어 기본값 보정
                (file.getMimeType() == null || file.getMimeType().isBlank()) ? "application/octet-stream" : file.getMimeType(),
                file.getSize() == null ? file.getContent().length : file.getSize(),
                file.getChecksum(),
                file.getUpdatedAt() != null ? file.getUpdatedAt() : file.getCreatedAt(),
                file.getContent()
        );
    }

    @Override
    public FileListResponse list(Integer companyId) {
        return fileMapper.toList(fileRepository.findByCompany_Id(companyId));
    }

    @Override
    public void delete(Integer companyId, Long fileId) {
        File file = fileRepository.findByIdAndCompany_Id(companyId, fileId)
                .orElseThrow(() -> new EntityNotFoundException("파일을 찾을 수 없습니다."));
        fileRepository.delete(file);
    }

    /* ================== 헬퍼 ================== */

    private static String extractExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return (dot >= 0 && dot < filename.length() - 1)
                ? filename.substring(dot + 1).toLowerCase()
                : "";
    }

    private static boolean isAllowed(String ext, String mime) {
        boolean extOk  = ALLOWED_EXT.contains(ext);
        boolean mimeOk = (mime == null) || ALLOWED_MIME.contains(mime);
        // 일부 브라우저/도구는 MIME을 비우고 올릴 수 있으므로, 확장자만 맞아도 허용
        return extOk && mimeOk;
    }

    private static String computeSha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (Exception e) {
            throw new RuntimeException("파일 체크섬 계산 실패", e);
        }
    }

    private static byte[] readAllBytes(MultipartFile mf) {
        try (InputStream is = mf.getInputStream()) {
            return is.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("파일 읽기 실패", e);
        }
    }
}
