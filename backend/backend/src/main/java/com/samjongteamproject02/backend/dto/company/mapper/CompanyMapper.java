package com.samjongteamproject02.backend.dto.company.mapper;

import com.samjongteamproject02.backend.domain.Company;
import com.samjongteamproject02.backend.dto.company.response.CompanyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "companyCode", target = "companyCode")
    @Mapping(source = "tierCdId", target = "tierCdId")
    @Mapping(source = "categoryCdId", target = "categoryCdId")
    @Mapping(source = "stateCdId", target = "stateCdId")
    CompanyResponse toResponse(Company company);
}
