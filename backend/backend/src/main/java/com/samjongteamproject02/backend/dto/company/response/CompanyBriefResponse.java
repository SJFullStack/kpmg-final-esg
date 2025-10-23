package com.samjongteamproject02.backend.dto.company.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompanyBriefResponse {
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private Integer tierCdId;
    private Integer stateCdId;
    private Integer parentId;
    private String aprvCd; // 모회사 가입 완료 시 한 번만 보여줄 용도
}
