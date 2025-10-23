package com.samjongteamproject02.backend.dto.company.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanySignupRequest {
    @NotBlank
    private String companyCode;      // 회사 ID (고유 코드)
    @NotBlank
    private String companyPw;      // 비밀번호
    @NotBlank
    private String companyName;    // 회사명
    @NotBlank
    private String companyCategory;// 업종 코드
    @Email
    private String email;
    private String department;
    private String phone;
}
