package com.samjongteamproject02.backend.dto.company.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {
    private Integer id;
    private String name;
    private String email;
    private String companyCode;
    private Integer tierCdId;
    private Integer categoryCdId;
    private Integer stateCdId;
    private String phone;
    private String department;
    // private String companyPw;
    private Integer parentId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
