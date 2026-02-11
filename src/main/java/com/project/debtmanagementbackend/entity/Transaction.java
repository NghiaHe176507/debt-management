package com.project.debtmanagementbackend.entity;
import com.project.debtmanagementbackend.entity.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction extends BaseEntity {

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(name = "transaction_date")
    private LocalDateTime transactionDate;

    private String note;

    @Column(name = "evidence_image")
    private String evidenceImage; // URL ảnh

    // Quan hệ với Debt (1 Debt có nhiều Transaction)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "debt_id", nullable = false)
    private Debt debt;
}