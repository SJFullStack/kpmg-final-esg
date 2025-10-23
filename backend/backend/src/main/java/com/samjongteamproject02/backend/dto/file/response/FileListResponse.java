package com.samjongteamproject02.backend.dto.file.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class FileListResponse {
    private List<FileItemResponse> items;
}
