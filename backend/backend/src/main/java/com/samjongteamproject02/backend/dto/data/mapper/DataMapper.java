package com.samjongteamproject02.backend.dto.data.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import com.samjongteamproject02.backend.domain.Code;
import com.samjongteamproject02.backend.domain.Data;
import com.samjongteamproject02.backend.dto.data.response.DataLoadResponse;

@Mapper(componentModel = "spring")
public interface DataMapper {

    @Mappings({
        @Mapping(source = "typeCode", target = "codeInfo", qualifiedByName = "toCodeInfoFromId"),
        @Mapping(source = "year",      target = "year"),
        @Mapping(source = "value",     target = "value"),
        @Mapping(source = "file.id",   target = "fileId"),
        @Mapping(source = "createdAt", target = "createdAt"),
        @Mapping(source = "updatedAt", target = "updatedAt")
    })
    DataLoadResponse.ItemDTO toItemDTO(Data data);

    default DataLoadResponse toLoadResponse(Data data) {
        return DataLoadResponse.builder()
                .items(java.util.List.of(toItemDTO(data)))
                .build();
    }

    // ✅ Code 엔티티 -> CodeInfo (모든 필드 매핑)
    @Named("toCodeInfo")
    default DataLoadResponse.CodeInfo toCodeInfo(Code code) {
        if (code == null) return null;
        return DataLoadResponse.CodeInfo.builder()
                .cdId(code.getId())
                .cdGroup(DataLoadResponse.CodeGroup.valueOf(code.getGroup().name()))
                .cdCode(code.getCode())
                .cdName(code.getName())
                .build();
    }

    // ✅ Integer -> CodeInfo (기존 호환성 유지)
    @Named("toCodeInfoFromId")
    default DataLoadResponse.CodeInfo toCodeInfoFromId(Integer typeCode) {
        if (typeCode == null) return null;
        return DataLoadResponse.CodeInfo.builder()
                .cdId(typeCode)
                .cdGroup(DataLoadResponse.CodeGroup.METRIC)
                .cdCode(0)  // 기본값
                .cdName("") // 기본값
                .build();
    }
}
