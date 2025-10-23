package com.samjongteamproject02.backend.dto.company.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanySigninRequest {
    @Email
    private String email;
    @NotBlank
    private String companyPw;
}
