package com.samjongteamproject02.backend.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "data")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@EntityListeners(Data.DataEntityListener.class)
public class Data {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ 정수 FK만 보관: ManyToOne 제거, Column만 유지
    @Column(name = "type_cd_id", nullable = false)
    private Integer typeCode;   // INT (FK → code.cd_id), 실제 연관은 걸지 않음

    @Column(nullable = false, precision = 25, scale = 6)
    private BigDecimal value;

    @Column(nullable = false)
    private int year;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ✅ file 은 실제 연관으로 유지 (BIGINT FK)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private File file;

    // 엔티티 리스너 클래스
    public static class DataEntityListener {
        
        @PrePersist
        public void prePersist(Data data) {
            LocalDateTime now = LocalDateTime.now();
            if (data.getCreatedAt() == null) {
                data.setCreatedAt(now);
            }
            if (data.getUpdatedAt() == null) {
                data.setUpdatedAt(now);
            }
        }
        
        @PreUpdate
        public void preUpdate(Data data) {
            data.setUpdatedAt(LocalDateTime.now());
        }
    }

}

