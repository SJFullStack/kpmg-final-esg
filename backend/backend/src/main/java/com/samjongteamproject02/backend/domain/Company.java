package com.samjongteamproject02.backend.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "company")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // INT
    private Integer id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "tier_cd_id", nullable = false)
    private Integer tierCdId;   // FK → code(cd_id)

    @Column(name = "category_cd_id", nullable = false)
    private Integer categoryCdId; // FK → code(cd_id)

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 255)
    private String department;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "aprv_cd", length = 255) // 스키마 255
    private String aprvCd;

    @Column(name = "state_cd_id", nullable = false)
    private Integer stateCdId; // FK → code(cd_id)

    @Column(nullable = false, length = 255)
    private String password;

    @Lob
    @Column
    private byte[] logo;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    @Column(name = "parent_id")
    private Integer parentId; // INT (상위 회사 id)

    @Column(name = "company_code", length = 64, unique = true)
    private String companyCode; // 유니크 코드 (NULL 허용)

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<File> files;
}
