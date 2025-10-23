package com.samjongteamproject02.backend.dto.company.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApproveChildRequest {
    /** COMPANY_TIER 그룹의 cd_id (예: 1차/2차/3차의 'id' 값) */
    @NotNull
    private Integer tierCdId;
}
