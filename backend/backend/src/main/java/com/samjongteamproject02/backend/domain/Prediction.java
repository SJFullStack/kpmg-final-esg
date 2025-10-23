package com.samjongteamproject02.backend.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(
    name = "prediction",
    indexes = {
        @Index(name = "idx_prediction_company_date", columnList = "company_id,horizon,pred_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = "company")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // BIGINT AUTO_INCREMENT

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company; // FK: company(id)

    @Column(name = "pred_scope1", precision = 25, scale = 6)
    private BigDecimal predScope1; // DECIMAL(25,6) NULL

    @Column(name = "pred_scope2", precision = 25, scale = 6)
    private BigDecimal predScope2; // DECIMAL(25,6) NULL

    @Column(name = "pred_scope3", precision = 25, scale = 6)
    private BigDecimal predScope3; // DECIMAL(25,6) NULL

    @Enumerated(EnumType.STRING)
    @Column(
        name = "horizon",
        nullable = false,
        columnDefinition = "ENUM('D','M','Q','Y')"
    )
    private Horizon horizon; // ENUM('D','M','Q','Y')

    @Column(name = "pred_date", nullable = false)
    private LocalDateTime predDate; // DATETIME NOT NULL

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt; // DATETIME DEFAULT CURRENT_TIMESTAMP

    public enum Horizon {
        D, M, Q, Y
    }
}
