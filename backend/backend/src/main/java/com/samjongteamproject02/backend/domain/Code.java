package com.samjongteamproject02.backend.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "code")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Code {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_id")
    private Integer id; // INT

    @Enumerated(EnumType.STRING)
    @Column(name = "cd_group", nullable = false)
    private CodeGroup group; // ENUM('COMPANY_TIER','DATA_TYPE','METRIC','STATUS','INDUSTRY')

    @Column(name = "cd_code", nullable = false)
    private int code; // 그룹 내 번호

    @Column(name = "cd_name", nullable = false, length = 255)
    private String name; // 표시명

    public enum CodeGroup {
        COMPANY_TIER, DATA_TYPE, METRIC, STATUS, INDUSTRY
    }
}
