package com.samjongteamproject02.backend.dto.company.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class CompanyMyDataRequest {
    @NotBlank
    private String companyName;    // 회사명
    @NotBlank
    private String companyCategory;// 업종 코드
    @Email
    private String email;
    private String department;
    private String phone;
}
