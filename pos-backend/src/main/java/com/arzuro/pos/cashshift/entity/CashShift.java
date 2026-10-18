
package com.arzuro.pos.cashshift.entity;

import com.arzuro.pos.common.enums.CashShiftStatus;
import com.arzuro.pos.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cash_shifts")
@Getter
@Setter
public class CashShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cashier_id", nullable = false)
    private User cashier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CashShiftStatus status = CashShiftStatus.OPEN;

    @Column(name = "opening_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal openingCash;

    @Column(name = "expected_closing_cash", precision = 14, scale = 2)
    private BigDecimal expectedClosingCash;

    @Column(name = "actual_closing_cash", precision = 14, scale = 2)
    private BigDecimal actualClosingCash;

    @Column(name = "cash_difference", precision = 14, scale = 2)
    private BigDecimal cashDifference;

    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(length = 500)
    private String openingNote;

    @Column(length = 500)
    private String closingNote;

    @PrePersist
    protected void onCreate() {
        if (openedAt == null) {
            openedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = CashShiftStatus.OPEN;
        }
        if (openingCash == null) {
            openingCash = BigDecimal.ZERO;
        }
    }
}
