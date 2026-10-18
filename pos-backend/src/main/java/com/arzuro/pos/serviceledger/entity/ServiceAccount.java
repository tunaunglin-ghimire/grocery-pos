
package com.arzuro.pos.serviceledger.entity;

import com.arzuro.pos.common.enums.ServiceBalanceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "service_accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_service_account_balance_type",
                        columnNames = "balance_type"
                )
        }
)
@Setter
@Getter
public class ServiceAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "balance_type", nullable = false, length = 30)
    private ServiceBalanceType balanceType;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
